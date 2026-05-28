package com.example.gestionbanco.domain.services.transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.transfer.CreateTransferUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.TransferPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para crear una transferencia.
 *
 * Reglas de negocio:
 *  - RN-TR01: Monto > 0.
 *  - RN-TR02: cuenta origen debe estar ACTIVE (RN-CT03).
 *  - RN-TR02b: cuenta destino debe existir y estar ACTIVE.
 *  - RN-TR03: saldo suficiente en cuenta origen.
 *  - RN-TR04: si el creador es BUSINESS_EMPLOYEE y la transferencia es de
 *             "alto monto" (>= highAmountThreshold), queda en AWAITING_APPROVAL.
 *             En otro caso se ejecuta inmediatamente (afectando saldos).
 *  - RN-TR06: no se permite transferir a la misma cuenta.
 *
 * Bitácora:
 *  - TRANSFER_CREATION siempre.
 *  - TRANSFER_EXECUTION cuando se ejecuta en este mismo flujo (no por aprobación).
 *
 * El umbral de alto monto es configurable en application.properties:
 *   bank.transfer.high-amount-threshold=10000000
 */
@Service
@RequiredArgsConstructor
public class CreateTransfer implements CreateTransferUseCase {

    private final TransferPort transferPort;
    private final BankAccountPort bankAccountPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    /**
     * Umbral por encima del cual una transferencia de empresa requiere aprobación.
     * Valor por defecto 10,000,000 (COP). Sobreescribible vía properties.
     */
    @Value("${bank.transfer.high-amount-threshold:10000000}")
    private BigDecimal highAmountThreshold;

    @Override
    @Transactional
    public Transfer createTransfer(String originAccount,
                                    String destinationAccount,
                                    BigDecimal amount,
                                    Long creatorUserId) {

        if (originAccount == null || originAccount.trim().isEmpty()) {
            throw new BusinessException("La cuenta origen es obligatoria");
        }
        if (destinationAccount == null || destinationAccount.trim().isEmpty()) {
            throw new BusinessException("La cuenta destino es obligatoria");
        }
        if (originAccount.trim().equals(destinationAccount.trim())) {
            throw new BusinessException("La cuenta origen y destino no pueden ser iguales");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto debe ser mayor a cero");
        }
        if (creatorUserId == null) {
            throw new BusinessException("El id del usuario creador es obligatorio");
        }

        User creator = userPort.findById(creatorUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario creador " + creatorUserId));

        // RN-TR02: cuenta origen.
        BankAccount origin = bankAccountPort.findByAccountNumber(originAccount.trim())
                .orElseThrow(() ->
                    new BusinessException("No existe la cuenta origen " + originAccount));
        if (origin.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "La cuenta origen no está ACTIVE (estado: " + origin.getAccountStatus() + ")");
        }

        // RN-TR02b: cuenta destino.
        BankAccount destination = bankAccountPort.findByAccountNumber(destinationAccount.trim())
                .orElseThrow(() ->
                    new BusinessException("No existe la cuenta destino " + destinationAccount));
        if (destination.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "La cuenta destino no está ACTIVE (estado: "
                        + destination.getAccountStatus() + ")");
        }

        // RN-TR03: saldo suficiente.
        if (origin.getCurrentBalance().compareTo(amount) < 0) {
            throw new BusinessException(
                "Saldo insuficiente. Disponible: " + origin.getCurrentBalance()
                        + ", solicitado: " + amount);
        }

        // RN-TR04: determinar si requiere aprobación.
        boolean isBusinessOrigin =
                origin.getAccountType() == AccountType.BUSINESS
                || creator.getSystemRole() == SystemRole.BUSINESS_EMPLOYEE;
        boolean requiresApproval =
                isBusinessOrigin && amount.compareTo(highAmountThreshold) >= 0;

        Transfer transfer = new Transfer();
        transfer.setOriginAccount(origin.getAccountNumber());
        transfer.setDestinationAccount(destination.getAccountNumber());
        transfer.setAmount(amount);
        transfer.setCreationDate(LocalDateTime.now());
        transfer.setCreatorUserId(creator.getIdUser());
        transfer.setTransferStatus(
                requiresApproval ? TransferStatus.AWAITING_APPROVAL : TransferStatus.PENDING);

        Transfer saved = transferPort.save(transfer);

        // Siempre bitácora de creación.
        Map<String, Object> creationDetail = new HashMap<>();
        creationDetail.put("originAccount", saved.getOriginAccount());
        creationDetail.put("destinationAccount", saved.getDestinationAccount());
        creationDetail.put("amount", saved.getAmount());
        creationDetail.put("requiresApproval", requiresApproval);
        creationDetail.put("status", saved.getTransferStatus().name());
        registerAudit.register(
                OperationType.TRANSFER_CREATION,
                creator.getIdUser(),
                creator.getSystemRole(),
                String.valueOf(saved.getIdTransfer()),
                creationDetail);

        // Si no requiere aprobación, se ejecuta inmediatamente.
        if (!requiresApproval) {
            saved = executeTransferImmediately(saved, origin, destination, creator);
        }

        return saved;
    }

    /**
     * Ejecuta la transferencia inmediatamente: actualiza saldos, marca como EXECUTED
     * y registra en bitácora la operación TRANSFER_EXECUTION.
     */
    private Transfer executeTransferImmediately(Transfer transfer,
                                                 BankAccount origin,
                                                 BankAccount destination,
                                                 User creator) {

        BigDecimal originBefore = origin.getCurrentBalance();
        BigDecimal destinationBefore = destination.getCurrentBalance();

        origin.setCurrentBalance(originBefore.subtract(transfer.getAmount()));
        destination.setCurrentBalance(destinationBefore.add(transfer.getAmount()));

        bankAccountPort.update(origin);
        bankAccountPort.update(destination);

        transfer.setTransferStatus(TransferStatus.EXECUTED);
        Transfer updated = transferPort.update(transfer);

        Map<String, Object> execDetail = new HashMap<>();
        execDetail.put("amount", transfer.getAmount());
        execDetail.put("originAccount", origin.getAccountNumber());
        execDetail.put("destinationAccount", destination.getAccountNumber());
        execDetail.put("balanceBeforeOrigin", originBefore);
        execDetail.put("balanceAfterOrigin", origin.getCurrentBalance());
        execDetail.put("balanceBeforeDestination", destinationBefore);
        execDetail.put("balanceAfterDestination", destination.getCurrentBalance());
        registerAudit.register(
                OperationType.TRANSFER_EXECUTION,
                creator.getIdUser(),
                creator.getSystemRole(),
                String.valueOf(updated.getIdTransfer()),
                execDetail);

        return updated;
    }
}

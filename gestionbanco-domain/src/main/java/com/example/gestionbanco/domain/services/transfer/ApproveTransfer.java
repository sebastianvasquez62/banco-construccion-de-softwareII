package com.example.gestionbanco.domain.services.transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.models.enums.TransferStatus;
import com.example.gestionbanco.domain.models.transfer.Transfer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.in.transfer.ApproveTransferUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.TransferPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para aprobar (y ejecutar) una transferencia AWAITING_APPROVAL.
 *
 * Reglas:
 *  - Solo BUSINESS_SUPERVISOR aprueba.
 *  - El supervisor debe pertenecer a la misma empresa de la cuenta origen
 *    (relatedEntityId del supervisor == holderId de la cuenta origen).
 *  - Estado actual debe ser AWAITING_APPROVAL.
 *  - Se vuelve a validar saldo (puede haber bajado entre la creación y la aprobación).
 *  - Cuentas origen y destino deben seguir ACTIVE al momento de la ejecución.
 *
 * Bitácora: TRANSFER_APPROVAL + TRANSFER_EXECUTION.
 */
@Service
@RequiredArgsConstructor
public class ApproveTransfer implements ApproveTransferUseCase {

    private final TransferPort transferPort;
    private final BankAccountPort bankAccountPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    @Transactional
    public Transfer approveTransfer(Long idTransfer, Long approverUserId) {

        if (idTransfer == null) {
            throw new BusinessException("El id de la transferencia es obligatorio");
        }
        if (approverUserId == null) {
            throw new BusinessException("El id del aprobador es obligatorio");
        }

        User approver = userPort.findById(approverUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario aprobador " + approverUserId));
        if (approver.getSystemRole() != SystemRole.BUSINESS_SUPERVISOR) {
            throw new BusinessException(
                "Solo un Supervisor de Empresa puede aprobar transferencias");
        }

        Transfer transfer = transferPort.findById(idTransfer)
                .orElseThrow(() ->
                    new BusinessException("No existe la transferencia " + idTransfer));

        if (transfer.getTransferStatus() != TransferStatus.AWAITING_APPROVAL) {
            throw new BusinessException(
                "La transferencia no está en AWAITING_APPROVAL (actual: "
                        + transfer.getTransferStatus() + ")");
        }

        BankAccount origin = bankAccountPort.findByAccountNumber(transfer.getOriginAccount())
                .orElseThrow(() ->
                    new BusinessException(
                        "La cuenta origen ya no existe: " + transfer.getOriginAccount()));
        BankAccount destination = bankAccountPort.findByAccountNumber(transfer.getDestinationAccount())
                .orElseThrow(() ->
                    new BusinessException(
                        "La cuenta destino ya no existe: " + transfer.getDestinationAccount()));

        // El supervisor solo puede aprobar transferencias de su empresa.
        if (approver.getRelatedEntityId() == null
                || !approver.getRelatedEntityId().equals(origin.getHolderId())) {
            throw new BusinessException(
                "El supervisor no pertenece a la empresa de la cuenta origen");
        }

        // Cuentas siguen activas.
        if (origin.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "La cuenta origen ya no está ACTIVE (estado: " + origin.getAccountStatus() + ")");
        }
        if (destination.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "La cuenta destino ya no está ACTIVE (estado: "
                        + destination.getAccountStatus() + ")");
        }

        // Saldo suficiente (puede haber cambiado).
        if (origin.getCurrentBalance().compareTo(transfer.getAmount()) < 0) {
            throw new BusinessException(
                "Saldo insuficiente al momento de aprobar. Disponible: "
                        + origin.getCurrentBalance() + ", requerido: " + transfer.getAmount());
        }

        // Registrar aprobación.
        transfer.setApproverUserId(approver.getIdUser());
        transfer.setApprovalDate(LocalDateTime.now());
        transfer.setTransferStatus(TransferStatus.APPROVED);
        transferPort.update(transfer);

        Map<String, Object> approvalDetail = new HashMap<>();
        approvalDetail.put("previousStatus", TransferStatus.AWAITING_APPROVAL.name());
        approvalDetail.put("newStatus", TransferStatus.APPROVED.name());
        approvalDetail.put("approverUserId", approver.getIdUser());
        registerAudit.register(
                OperationType.TRANSFER_APPROVAL,
                approver.getIdUser(),
                approver.getSystemRole(),
                String.valueOf(transfer.getIdTransfer()),
                approvalDetail);

        // Ejecutar movimiento de fondos.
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
                approver.getIdUser(),
                approver.getSystemRole(),
                String.valueOf(updated.getIdTransfer()),
                execDetail);

        return updated;
    }
}

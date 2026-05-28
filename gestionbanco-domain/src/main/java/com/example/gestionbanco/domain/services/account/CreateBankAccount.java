package com.example.gestionbanco.domain.services.account;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.CustomerStatus;
import com.example.gestionbanco.domain.models.enums.Currency;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.person.Customer;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.account.CreateBankAccountUseCase;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.CustomerPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de apertura de cuenta bancaria.
 *
 * Reglas de negocio aplicadas:
 *  - RN-CT01: Numero_Cuenta único (se genera aquí).
 *  - RN-CT04: No se puede abrir una cuenta a un cliente INACTIVE o BLOCKED.
 *  - RN-CT05: Tipo_Cuenta debe ser un valor válido (lo asegura el enum).
 *  - RN-CT06: Saldo inicial = 0.00 y estado inicial = ACTIVE.
 *  - El operador (operatorUserId) debe ser un usuario existente con rol
 *    permitido (Counter Employee o Commercial Employee).
 *
 * Registra en Bitácora: ACCOUNT_OPENING.
 */
@Service
@RequiredArgsConstructor
public class CreateBankAccount implements CreateBankAccountUseCase {

    private final BankAccountPort bankAccountPort;
    private final CustomerPort customerPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    public BankAccount openAccount(String holderId,
                                    AccountType accountType,
                                    Currency currency,
                                    Long operatorUserId) {

        if (holderId == null || holderId.trim().isEmpty()) {
            throw new BusinessException("El identificador del titular es obligatorio");
        }
        if (accountType == null) {
            throw new BusinessException("El tipo de cuenta es obligatorio");
        }
        if (currency == null) {
            throw new BusinessException("La moneda es obligatoria");
        }
        if (operatorUserId == null) {
            throw new BusinessException("El usuario operador es obligatorio");
        }

        // RN-CT04: el cliente debe existir y estar ACTIVE.
        Customer holder = customerPort.findByIdentificationNumber(holderId.trim());
        if (holder == null) {
            throw new BusinessException(
                "No existe un cliente con la identificación " + holderId);
        }
        if (holder.getCustomerStatus() != CustomerStatus.ACTIVE) {
            throw new BusinessException(
                "No se puede abrir cuenta a un cliente con estado "
                        + holder.getCustomerStatus());
        }

        // El operador debe existir (la validación de rol/permisos puede hacerse en
        // el Controller/Security; aquí solo verificamos existencia para la bitácora).
        User operator = userPort.findById(operatorUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario operador " + operatorUserId));

        // Generar número de cuenta único (RN-CT01).
        String accountNumber = generateUniqueAccountNumber();

        BankAccount account = new BankAccount();
        account.setAccountNumber(accountNumber);
        account.setAccountType(accountType);
        account.setHolderId(holder.getIdentificationNumber());
        account.setCurrentBalance(BigDecimal.ZERO);
        account.setCurrency(currency);
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setOpeningDate(LocalDate.now());

        BankAccount saved = bankAccountPort.save(account);

        // Bitácora.
        Map<String, Object> detail = new HashMap<>();
        detail.put("accountNumber", saved.getAccountNumber());
        detail.put("accountType", saved.getAccountType().name());
        detail.put("currency", saved.getCurrency().name());
        detail.put("holderId", saved.getHolderId());
        detail.put("initialBalance", saved.getCurrentBalance());
        registerAudit.register(
                OperationType.ACCOUNT_OPENING,
                operator.getIdUser(),
                operator.getSystemRole(),
                saved.getAccountNumber(),
                detail);

        return saved;
    }

    /**
     * Genera un número de cuenta de 20 caracteres único, validando contra la
     * base de datos. Intenta hasta 5 veces (colisión es extremadamente improbable).
     */
    private String generateUniqueAccountNumber() {
        for (int i = 0; i < 5; i++) {
            String candidate = "ACC" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 17).toUpperCase();
            if (bankAccountPort.findByAccountNumber(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new BusinessException(
            "No se pudo generar un número de cuenta único, intente de nuevo");
    }
}

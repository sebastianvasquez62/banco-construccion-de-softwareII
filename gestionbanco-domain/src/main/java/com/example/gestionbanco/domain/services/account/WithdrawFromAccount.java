package com.example.gestionbanco.domain.services.account;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.user.User;
import com.example.gestionbanco.domain.ports.in.account.WithdrawUseCase;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;
import com.example.gestionbanco.domain.ports.out.UserPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de retiro de cuenta.
 *
 * Reglas:
 *  - Monto > 0.
 *  - RN-CT03: cuenta debe estar ACTIVE.
 *  - RN-CT02: saldo suficiente para cubrir el retiro.
 *
 * Registra en Bitácora: ACCOUNT_WITHDRAWAL.
 */
@Service
@RequiredArgsConstructor
public class WithdrawFromAccount implements WithdrawUseCase {

    private final BankAccountPort bankAccountPort;
    private final UserPort userPort;
    private final RegisterAuditUseCase registerAudit;

    @Override
    @Transactional
    public BankAccount withdraw(String accountNumber, BigDecimal amount, Long operatorUserId) {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BusinessException("El número de cuenta es obligatorio");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("El monto del retiro debe ser mayor a cero");
        }
        if (operatorUserId == null) {
            throw new BusinessException("El usuario operador es obligatorio");
        }

        BankAccount account = bankAccountPort.findByAccountNumber(accountNumber.trim())
                .orElseThrow(() ->
                    new BusinessException("No existe la cuenta " + accountNumber));

        // RN-CT03
        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(
                "No se puede operar la cuenta porque está " + account.getAccountStatus());
        }

        // RN-CT02: saldo suficiente.
        if (account.getCurrentBalance().compareTo(amount) < 0) {
            throw new BusinessException(
                "Saldo insuficiente. Disponible: " + account.getCurrentBalance()
                        + ", solicitado: " + amount);
        }

        User operator = userPort.findById(operatorUserId)
                .orElseThrow(() ->
                    new BusinessException("No existe el usuario operador " + operatorUserId));

        BigDecimal balanceBefore = account.getCurrentBalance();
        BigDecimal balanceAfter = balanceBefore.subtract(amount);
        account.setCurrentBalance(balanceAfter);

        BankAccount updated = bankAccountPort.update(account);

        // Bitácora.
        Map<String, Object> detail = new HashMap<>();
        detail.put("amount", amount);
        detail.put("balanceBefore", balanceBefore);
        detail.put("balanceAfter", balanceAfter);
        registerAudit.register(
                OperationType.ACCOUNT_WITHDRAWAL,
                operator.getIdUser(),
                operator.getSystemRole(),
                updated.getAccountNumber(),
                detail);

        return updated;
    }
}

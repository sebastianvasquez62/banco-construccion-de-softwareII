package com.example.gestionbanco.domain.ports.in.account;

import java.math.BigDecimal;
import com.example.gestionbanco.domain.models.account.BankAccount;

/**
 * Caso de uso: retiro de una cuenta. RN-CT03 valida saldo y estado. Registra en bitácora.
 */
public interface WithdrawUseCase {

    BankAccount withdraw(String accountNumber, BigDecimal amount, Long operatorUserId);
}

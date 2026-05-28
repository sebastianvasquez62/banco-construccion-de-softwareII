package com.example.gestionbanco.domain.ports.in.account;

import java.math.BigDecimal;
import com.example.gestionbanco.domain.models.account.BankAccount;

/**
 * Caso de uso: depósito en una cuenta. Registra en bitácora.
 */
public interface DepositUseCase {

    BankAccount deposit(String accountNumber, BigDecimal amount, Long operatorUserId);
}

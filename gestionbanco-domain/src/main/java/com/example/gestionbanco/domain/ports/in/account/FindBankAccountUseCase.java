package com.example.gestionbanco.domain.ports.in.account;

import java.math.BigDecimal;
import java.util.List;
import com.example.gestionbanco.domain.models.account.BankAccount;

/**
 * Caso de uso: consultas sobre cuentas bancarias.
 */
public interface FindBankAccountUseCase {

    BankAccount findByAccountNumber(String accountNumber);

    BigDecimal getBalance(String accountNumber);

    List<BankAccount> findByHolderId(String holderId);

    List<BankAccount> findAll();
}

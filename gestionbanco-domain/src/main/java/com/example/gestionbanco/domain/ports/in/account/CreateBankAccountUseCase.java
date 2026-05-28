package com.example.gestionbanco.domain.ports.in.account;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.models.enums.Currency;

/**
 * Caso de uso: apertura de cuenta para un cliente existente.
 * Solo el Empleado de Ventanilla o Comercial registra esto.
 */
public interface CreateBankAccountUseCase {

    BankAccount openAccount(String holderId, AccountType accountType, Currency currency, Long operatorUserId);
}

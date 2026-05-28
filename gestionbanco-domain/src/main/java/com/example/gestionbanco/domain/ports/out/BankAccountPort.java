package com.example.gestionbanco.domain.ports.out;

import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;

/**
 * Puerto de salida para persistencia de BankAccount (Cuenta Bancaria).
 */
public interface BankAccountPort {

    BankAccount save(BankAccount bankAccount);

    BankAccount update(BankAccount bankAccount);

    Optional<BankAccount> findById(Long idAccount);

    /**
     * Para validar unicidad del número de cuenta (RN-CT01).
     */
    Optional<BankAccount> findByAccountNumber(String accountNumber);

    /**
     * Todas las cuentas de un titular (Customer.identificationNumber).
     */
    List<BankAccount> findByHolderId(String holderId);

    List<BankAccount> findByAccountType(AccountType accountType);

    List<BankAccount> findByAccountStatus(AccountStatus status);

    List<BankAccount> findAll();

    void deleteById(Long idAccount);
}

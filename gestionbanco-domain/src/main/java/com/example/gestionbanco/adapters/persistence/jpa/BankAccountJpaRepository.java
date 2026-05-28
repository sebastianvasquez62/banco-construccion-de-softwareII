package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;

public interface BankAccountJpaRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    List<BankAccount> findByHolderId(String holderId);
    List<BankAccount> findByAccountType(AccountType accountType);
    List<BankAccount> findByAccountStatus(AccountStatus status);
}

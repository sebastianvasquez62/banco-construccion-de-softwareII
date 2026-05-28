package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.account.BankAccount;
import com.example.gestionbanco.domain.models.enums.AccountStatus;
import com.example.gestionbanco.domain.models.enums.AccountType;
import com.example.gestionbanco.domain.ports.out.BankAccountPort;

@Component
public class BankAccountPersistenceAdapter implements BankAccountPort {

    private final BankAccountJpaRepository repo;

    public BankAccountPersistenceAdapter(BankAccountJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public BankAccount save(BankAccount bankAccount) {
        return repo.save(bankAccount);
    }

    @Override
    public BankAccount update(BankAccount bankAccount) {
        return repo.save(bankAccount);
    }

    @Override
    public Optional<BankAccount> findById(Long idAccount) {
        return repo.findById(idAccount);
    }

    @Override
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        return repo.findByAccountNumber(accountNumber);
    }

    @Override
    public List<BankAccount> findByHolderId(String holderId) {
        return repo.findByHolderId(holderId);
    }

    @Override
    public List<BankAccount> findByAccountType(AccountType accountType) {
        return repo.findByAccountType(accountType);
    }

    @Override
    public List<BankAccount> findByAccountStatus(AccountStatus status) {
        return repo.findByAccountStatus(status);
    }

    @Override
    public List<BankAccount> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long idAccount) {
        repo.deleteById(idAccount);
    }
}

package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.ports.out.LoanPort;

@Component
public class LoanPersistenceAdapter implements LoanPort {

    private final LoanJpaRepository repo;

    public LoanPersistenceAdapter(LoanJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Loan save(Loan loan) {
        return repo.save(loan);
    }

    @Override
    public Loan update(Loan loan) {
        return repo.save(loan);
    }

    @Override
    public Optional<Loan> findById(Long idLoan) {
        return repo.findById(idLoan);
    }

    @Override
    public List<Loan> findByApplicantClientId(String clientId) {
        return repo.findByApplicantClientId(clientId);
    }

    @Override
    public List<Loan> findByLoanStatus(LoanStatus status) {
        return repo.findByLoanStatus(status);
    }

    @Override
    public List<Loan> findAll() {
        return repo.findAll();
    }

    @Override
    public void deleteById(Long idLoan) {
        repo.deleteById(idLoan);
    }
}

package com.example.gestionbanco.adapters.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.gestionbanco.domain.models.loan.Loan;
import com.example.gestionbanco.domain.models.enums.LoanStatus;

public interface LoanJpaRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByApplicantClientId(String clientId);
    List<Loan> findByLoanStatus(LoanStatus status);
}

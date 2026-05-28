package com.example.gestionbanco.domain.ports.in.loan;

import java.util.List;
import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Caso de uso: consultas de préstamos.
 */
public interface FindLoanUseCase {

    Loan findById(Long idLoan);

    List<Loan> findByApplicantClientId(String applicantClientId);

    List<Loan> findByLoanStatus(LoanStatus status);

    List<Loan> findAll();
}

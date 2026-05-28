package com.example.gestionbanco.domain.ports.out;

import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.enums.LoanStatus;
import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Puerto de salida para persistencia de Loan (Préstamo).
 */
public interface LoanPort {

    Loan save(Loan loan);

    Loan update(Loan loan);

    Optional<Loan> findById(Long idLoan);

    /**
     * Todos los préstamos de un cliente (por identificationNumber).
     */
    List<Loan> findByApplicantClientId(String applicantClientId);

    List<Loan> findByLoanStatus(LoanStatus status);

    List<Loan> findAll();

    void deleteById(Long idLoan);
}

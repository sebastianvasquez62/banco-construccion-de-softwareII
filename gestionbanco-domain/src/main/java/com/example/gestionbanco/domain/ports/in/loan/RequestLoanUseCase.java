package com.example.gestionbanco.domain.ports.in.loan;

import java.math.BigDecimal;
import com.example.gestionbanco.domain.models.enums.LoanType;
import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Caso de uso: solicitar un nuevo préstamo. El estado inicial es UNDER_STUDY.
 * Lo invocan: Cliente Persona Natural, Cliente Empresa o Empleado Comercial.
 */
public interface RequestLoanUseCase {

    Loan requestLoan(String applicantClientId, LoanType loanType, BigDecimal requestedAmount, BigDecimal interestRate, Integer termMonths, Long requesterUserId);
}

package com.example.gestionbanco.domain.ports.in.loan;

import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Caso de uso: rechazar un préstamo.
 * RN-PR03: solo Analista Interno. Registra en Bitácora.
 */
public interface RejectLoanUseCase {

    Loan rejectLoan(Long idLoan, Long analystUserId, String reason);
}

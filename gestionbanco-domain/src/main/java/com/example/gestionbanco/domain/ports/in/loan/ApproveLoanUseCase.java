package com.example.gestionbanco.domain.ports.in.loan;

import java.math.BigDecimal;
import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Caso de uso: aprobar un préstamo.
 * RN-PR03: solo Analista Interno. Registra en Bitácora.
 */
public interface ApproveLoanUseCase {

    Loan approveLoan(Long idLoan, BigDecimal approvedAmount, Long analystUserId);
}

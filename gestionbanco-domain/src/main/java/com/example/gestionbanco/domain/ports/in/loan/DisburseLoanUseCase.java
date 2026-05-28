package com.example.gestionbanco.domain.ports.in.loan;

import com.example.gestionbanco.domain.models.loan.Loan;

/**
 * Caso de uso: desembolsar un préstamo aprobado a la cuenta destino.
 * RN-PR04 + RN-PR06: la cuenta debe estar ACTIVE y se aumenta el saldo.
 * Registra en Bitácora.
 */
public interface DisburseLoanUseCase {

    Loan disburseLoan(Long idLoan, String disbursementAccount, Long analystUserId);
}

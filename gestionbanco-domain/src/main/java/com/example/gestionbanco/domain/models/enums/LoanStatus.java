package com.example.gestionbanco.domain.models.enums;

/**
 * Estado del proceso del Préstamo.
 * RN-PR01: Transición permitida: UNDER_STUDY -> APPROVED|REJECTED -> DISBURSED.
 */
public enum LoanStatus {
    UNDER_STUDY,
    APPROVED,
    REJECTED,
    DISBURSED,
    IN_ARREARS,
    CANCELLED
}

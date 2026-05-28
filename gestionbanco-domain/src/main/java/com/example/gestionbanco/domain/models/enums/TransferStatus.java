package com.example.gestionbanco.domain.models.enums;

/**
 * Estado de la Transferencia.
 * RN-TR04: Si lleva más de 1h en AWAITING_APPROVAL pasa automáticamente a EXPIRED.
 */
public enum TransferStatus {
    PENDING,
    AWAITING_APPROVAL,
    APPROVED,
    EXECUTED,
    REJECTED,
    EXPIRED,
    FAILED
}

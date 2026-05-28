package com.example.gestionbanco.domain.models.enums;

/**
 * Tipo de operación que se registra en la Bitácora de Operaciones (NoSQL).
 */
public enum OperationType {
    CUSTOMER_REGISTRATION,
    USER_REGISTRATION,
    USER_UPDATE,
    ACCOUNT_OPENING,
    ACCOUNT_DEPOSIT,
    ACCOUNT_WITHDRAWAL,
    LOAN_REQUEST,
    LOAN_APPROVAL,
    LOAN_REJECTION,
    LOAN_DISBURSEMENT,
    TRANSFER_CREATION,
    TRANSFER_APPROVAL,
    TRANSFER_REJECTION,
    TRANSFER_EXECUTION,
    TRANSFER_EXPIRATION
}

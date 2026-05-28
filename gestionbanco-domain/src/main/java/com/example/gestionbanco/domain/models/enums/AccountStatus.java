package com.example.gestionbanco.domain.models.enums;

/**
 * Estado de la Cuenta Bancaria.
 * RN-CT02: No se permiten operaciones en cuentas BLOCKED o CANCELLED.
 */
public enum AccountStatus {
    ACTIVE,
    BLOCKED,
    CANCELLED
}

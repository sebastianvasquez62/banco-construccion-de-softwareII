package com.example.gestionbanco.domain.models.enums;

/**
 * Estado del Usuario del sistema.
 * RN-UR01: No se puede operar con usuarios INACTIVE o LOCKED.
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    LOCKED
}

package com.example.gestionbanco.domain.models.enums;

/**
 * Roles del sistema según el documento de requerimientos.
 * Define quién puede ejecutar qué operaciones (ver Restricciones de Acceso por Rol).
 */
public enum SystemRole {
    INDIVIDUAL_CUSTOMER,
    BUSINESS_CUSTOMER,
    COUNTER_EMPLOYEE,
    COMMERCIAL_EMPLOYEE,
    BUSINESS_EMPLOYEE,
    BUSINESS_SUPERVISOR,
    INTERNAL_BANK_ANALYST
}

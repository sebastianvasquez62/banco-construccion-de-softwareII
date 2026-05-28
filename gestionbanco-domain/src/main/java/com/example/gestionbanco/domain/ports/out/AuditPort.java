package com.example.gestionbanco.domain.ports.out;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;

/**
 * Puerto de salida para persistencia de AuditRecord (Bitácora de Operaciones).
 *
 * Adapter: MongoDB.
 * Es la única vista NoSQL del sistema. Toda operación significativa debe
 * generar un AuditRecord mediante este puerto.
 */
public interface AuditPort {

    AuditRecord save(AuditRecord auditRecord);

    Optional<AuditRecord> findById(String idAuditRecord);

    List<AuditRecord> findByUserId(Long userId);

    List<AuditRecord> findByOperationType(OperationType operationType);

    /**
     * Para que un cliente vea solo su historial: filtra por affectedProductId
     * (número de cuenta, id de préstamo, id de transferencia).
     */
    List<AuditRecord> findByAffectedProductId(String affectedProductId);

    /**
     * Búsqueda por rango de fechas (útil para reportes de auditoría).
     */
    List<AuditRecord> findByDateRange(LocalDateTime from, LocalDateTime to);

    List<AuditRecord> findAll();
}

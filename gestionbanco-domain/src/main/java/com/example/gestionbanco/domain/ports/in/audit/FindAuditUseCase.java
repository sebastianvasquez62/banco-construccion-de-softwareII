package com.example.gestionbanco.domain.ports.in.audit;

import java.util.List;
import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;

/**
 * Caso de uso: consultar la Bitácora.
 * El Analista Interno tiene acceso completo;
 * un cliente solo ve los registros donde affectedProductId pertenece a sus productos.
 */
public interface FindAuditUseCase {

    AuditRecord findById(String idAuditRecord);

    List<AuditRecord> findByUserId(Long userId);

    List<AuditRecord> findByOperationType(OperationType operationType);

    List<AuditRecord> findByAffectedProductId(String affectedProductId);

    List<AuditRecord> findAll();
}

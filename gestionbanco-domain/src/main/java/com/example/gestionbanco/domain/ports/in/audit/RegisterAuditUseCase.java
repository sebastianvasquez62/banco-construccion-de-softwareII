package com.example.gestionbanco.domain.ports.in.audit;

import java.util.Map;
import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;

/**
 * Caso de uso: registrar una entrada en la Bitácora de Operaciones (NoSQL).
 * Los demás servicios inyectan esta interfaz para anotar operaciones importantes.
 */
public interface RegisterAuditUseCase {

    AuditRecord register(OperationType operationType, Long userId, SystemRole userRole, String affectedProductId, Map<String, Object> detailData);
}

package com.example.gestionbanco.domain.services.audit;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.ports.in.audit.FindAuditUseCase;
import com.example.gestionbanco.domain.ports.out.AuditPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de consulta de la Bitácora de Operaciones.
 *
 * El control de acceso por rol (Cliente solo ve sus productos, Analista ve todo)
 * se aplica en la capa de Controller/Application al validar el token/sesión.
 * Aquí solo se ofrecen los métodos de consulta.
 */
@Service
@RequiredArgsConstructor
public class FindAuditRecord implements FindAuditUseCase {

    private final AuditPort auditPort;

    @Override
    public AuditRecord findById(String idAuditRecord) {
        if (idAuditRecord == null || idAuditRecord.trim().isEmpty()) {
            throw new BusinessException("El id de la bitácora es obligatorio");
        }
        return auditPort.findById(idAuditRecord)
                .orElseThrow(() ->
                    new BusinessException("No existe registro de bitácora con id " + idAuditRecord));
    }

    @Override
    public List<AuditRecord> findByUserId(Long userId) {
        if (userId == null) {
            throw new BusinessException("El id del usuario es obligatorio");
        }
        return auditPort.findByUserId(userId);
    }

    @Override
    public List<AuditRecord> findByOperationType(OperationType operationType) {
        if (operationType == null) {
            throw new BusinessException("El tipo de operación es obligatorio");
        }
        return auditPort.findByOperationType(operationType);
    }

    @Override
    public List<AuditRecord> findByAffectedProductId(String affectedProductId) {
        if (affectedProductId == null || affectedProductId.trim().isEmpty()) {
            throw new BusinessException("El id del producto es obligatorio");
        }
        return auditPort.findByAffectedProductId(affectedProductId.trim());
    }

    @Override
    public List<AuditRecord> findAll() {
        return auditPort.findAll();
    }
}

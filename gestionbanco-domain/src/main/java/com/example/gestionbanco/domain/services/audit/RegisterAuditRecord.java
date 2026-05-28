package com.example.gestionbanco.domain.services.audit;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.gestionbanco.domain.exceptions.BusinessException;
import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.out.AuditPort;

import lombok.RequiredArgsConstructor;

/**
 * Servicio para registrar operaciones en la Bitácora de Operaciones (MongoDB).
 *
 * Es inyectado por los demás servicios para anotar operaciones críticas
 * (apertura de cuenta, ejecución de transferencia, desembolso de préstamo, etc.).
 *
 * Cada AuditRecord es un documento independiente, inmutable.
 * El ID se genera con UUID para evitar colisiones entre instancias.
 */
@Service
@RequiredArgsConstructor
public class RegisterAuditRecord implements RegisterAuditUseCase {

    private final AuditPort auditPort;

    @Override
    public AuditRecord register(OperationType operationType,
                                 Long userId,
                                 SystemRole userRole,
                                 String affectedProductId,
                                 Map<String, Object> detailData) {

        // Validaciones mínimas: campos obligatorios.
        if (operationType == null) {
            throw new BusinessException("El tipo de operación es obligatorio para la bitácora");
        }
        if (userId == null) {
            throw new BusinessException("El id del usuario es obligatorio para la bitácora");
        }
        if (userRole == null) {
            throw new BusinessException("El rol del usuario es obligatorio para la bitácora");
        }
        if (affectedProductId == null || affectedProductId.trim().isEmpty()) {
            throw new BusinessException(
                "El id del producto afectado es obligatorio para la bitácora");
        }

        // Si no llegan detalles, registrar un Map vacío en lugar de null.
        Map<String, Object> safeDetail = detailData != null
                ? new HashMap<>(detailData)
                : new HashMap<>();

        AuditRecord record = new AuditRecord();
        record.setIdAuditRecord(UUID.randomUUID().toString());
        record.setOperationType(operationType);
        record.setOperationDateTime(LocalDateTime.now());
        record.setUserId(userId);
        record.setUserRole(userRole);
        record.setAffectedProductId(affectedProductId.trim());
        record.setDetailData(safeDetail);

        return auditPort.save(record);
    }
}

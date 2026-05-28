package com.example.gestionbanco.adapters.audit;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.models.enums.SystemRole;
import com.example.gestionbanco.domain.ports.in.audit.RegisterAuditUseCase;
import com.example.gestionbanco.domain.ports.out.AuditPort;

@Component
public class RegisterAuditService implements RegisterAuditUseCase {

    private final AuditPort auditPort;

    public RegisterAuditService(AuditPort auditPort) {
        this.auditPort = auditPort;
    }

    @Override
    public AuditRecord register(OperationType operationType, Long userId, SystemRole userRole, String affectedProductId, Map<String, Object> detailData) {
        AuditRecord record = new AuditRecord();
        record.setOperationDateTime(LocalDateTime.now());
        record.setOperationType(operationType);
        record.setUserId(userId);
        record.setUserRole(userRole);
        record.setAffectedProductId(affectedProductId);
        record.setDetailData(detailData);
        return auditPort.save(record);
    }
}

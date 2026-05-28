package com.example.gestionbanco.adapters.persistence.mongo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.gestionbanco.domain.models.audit.AuditRecord;
import com.example.gestionbanco.domain.models.enums.OperationType;
import com.example.gestionbanco.domain.ports.out.AuditPort;

@Component
public class AuditPersistenceAdapter implements AuditPort {

    private final AuditMongoRepository repo;

    public AuditPersistenceAdapter(AuditMongoRepository repo) {
        this.repo = repo;
    }

    @Override
    public AuditRecord save(AuditRecord auditRecord) {
        return repo.save(auditRecord);
    }

    @Override
    public Optional<AuditRecord> findById(String idAuditRecord) {
        return repo.findById(idAuditRecord);
    }

    @Override
    public List<com.example.gestionbanco.domain.models.audit.AuditRecord> findByUserId(Long userId) {
        return repo.findAll().stream().filter(r -> r.getUserId() != null && r.getUserId().equals(userId)).toList();
    }

    @Override
    public List<com.example.gestionbanco.domain.models.audit.AuditRecord> findByOperationType(OperationType operationType) {
        return repo.findAll().stream().filter(r -> r.getOperationType() == operationType).toList();
    }

    @Override
    public List<com.example.gestionbanco.domain.models.audit.AuditRecord> findByAffectedProductId(String affectedProductId) {
        return repo.findAll().stream().filter(r -> affectedProductId.equals(r.getAffectedProductId())).toList();
    }

    @Override
    public List<com.example.gestionbanco.domain.models.audit.AuditRecord> findByDateRange(java.time.LocalDateTime from, java.time.LocalDateTime to) {
        return repo.findAll().stream().filter(r -> r.getOperationDateTime() != null && !r.getOperationDateTime().isBefore(from) && !r.getOperationDateTime().isAfter(to)).toList();
    }

    @Override
    public List<com.example.gestionbanco.domain.models.audit.AuditRecord> findAll() {
        return repo.findAll();
    }
}

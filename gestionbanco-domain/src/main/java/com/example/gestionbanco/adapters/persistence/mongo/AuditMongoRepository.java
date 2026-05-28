package com.example.gestionbanco.adapters.persistence.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.gestionbanco.domain.models.audit.AuditRecord;

public interface AuditMongoRepository extends MongoRepository<AuditRecord, String> {
}

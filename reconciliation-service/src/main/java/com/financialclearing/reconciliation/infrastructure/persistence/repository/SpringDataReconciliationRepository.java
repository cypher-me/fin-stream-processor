package com.financialclearing.reconciliation.infrastructure.persistence.repository;

import com.financialclearing.reconciliation.infrastructure.persistence.entity.ReconciliationRecordDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataReconciliationRepository extends MongoRepository<ReconciliationRecordDocument, String> {
}

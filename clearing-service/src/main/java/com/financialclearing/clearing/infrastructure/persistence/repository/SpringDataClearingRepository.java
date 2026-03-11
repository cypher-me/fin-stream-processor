package com.financialclearing.clearing.infrastructure.persistence.repository;

import com.financialclearing.clearing.infrastructure.persistence.entity.ClearingRecordDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SpringDataClearingRepository extends MongoRepository<ClearingRecordDocument, String> {
    Optional<ClearingRecordDocument> findByTransactionId(String transactionId);
}

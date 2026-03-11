package com.financialclearing.saga.infrastructure.persistence.repository;

import com.financialclearing.saga.infrastructure.persistence.entity.SagaInstanceDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataSagaRepository extends MongoRepository<SagaInstanceDocument, String> {
    Optional<SagaInstanceDocument> findByTransactionId(String transactionId);
    List<SagaInstanceDocument> findByStatus(String status);
}

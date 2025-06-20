package com.financialclearing.transaction.infrastructure.persistence.repository;

import com.financialclearing.transaction.infrastructure.persistence.entity.TransactionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataTransactionRepository extends MongoRepository<TransactionDocument, String> {
}

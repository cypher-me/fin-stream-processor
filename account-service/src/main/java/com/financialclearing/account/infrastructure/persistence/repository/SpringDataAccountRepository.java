package com.financialclearing.account.infrastructure.persistence.repository;

import com.financialclearing.account.infrastructure.persistence.entity.AccountDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataAccountRepository extends MongoRepository<AccountDocument, String> {
}

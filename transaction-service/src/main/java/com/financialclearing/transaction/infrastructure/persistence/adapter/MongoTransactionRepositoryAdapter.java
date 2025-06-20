package com.financialclearing.transaction.infrastructure.persistence.adapter;

import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.model.TransactionId;
import com.financialclearing.transaction.domain.port.outbound.TransactionRepository;
import com.financialclearing.transaction.infrastructure.persistence.entity.TransactionDocument;
import com.financialclearing.transaction.infrastructure.persistence.mapper.TransactionDocumentMapper;
import com.financialclearing.transaction.infrastructure.persistence.repository.SpringDataTransactionRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MongoTransactionRepositoryAdapter implements TransactionRepository {

    private final SpringDataTransactionRepository springDataTransactionRepository;

    public MongoTransactionRepositoryAdapter(SpringDataTransactionRepository springDataTransactionRepository) {
        this.springDataTransactionRepository = springDataTransactionRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionDocument document = TransactionDocumentMapper.toDocument(transaction);
        TransactionDocument savedDocument = springDataTransactionRepository.save(document);
        return TransactionDocumentMapper.toDomain(savedDocument);
    }

    @Override
    public Optional<Transaction> findById(TransactionId transactionId) {
        return springDataTransactionRepository.findById(transactionId.value())
                .map(TransactionDocumentMapper::toDomain);
    }
}

package com.financialclearing.transaction.domain.port.outbound;

import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.model.TransactionId;

import java.util.Optional;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(TransactionId transactionId);
}

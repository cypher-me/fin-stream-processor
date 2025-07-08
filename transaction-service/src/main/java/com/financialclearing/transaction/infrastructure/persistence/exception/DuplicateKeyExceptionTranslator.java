package com.financialclearing.transaction.infrastructure.persistence.exception;

import com.financialclearing.common.exception.DuplicateTransactionException;
import com.mongodb.MongoWriteException;
import org.springframework.dao.DuplicateKeyException;

public final class DuplicateKeyExceptionTranslator {

    private DuplicateKeyExceptionTranslator() {
    }

    public static void translateIfDuplicateKey(RuntimeException ex, String transactionId) {
        if (ex instanceof DuplicateKeyException || ex.getCause() instanceof MongoWriteException) {
            throw new DuplicateTransactionException(
                    "Duplicate transaction detected for id: " + transactionId);
        }
        throw ex;
    }
}

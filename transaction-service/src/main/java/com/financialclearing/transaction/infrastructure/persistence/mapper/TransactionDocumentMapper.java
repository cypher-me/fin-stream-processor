package com.financialclearing.transaction.infrastructure.persistence.mapper;

import com.financialclearing.transaction.domain.model.Money;
import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.model.TransactionStatus;
import com.financialclearing.transaction.infrastructure.persistence.entity.TransactionDocument;

import java.util.Currency;

public final class TransactionDocumentMapper {

    private TransactionDocumentMapper() {
    }

    public static TransactionDocument toDocument(Transaction transaction) {
        TransactionDocument document = new TransactionDocument();
        document.setId(transaction.getTransactionId().value());
        document.setSourceAccountId(transaction.getSourceAccountId().value());
        document.setDestinationAccountId(transaction.getDestinationAccountId().value());
        document.setAmount(transaction.getAmount().amount());
        document.setCurrency(transaction.getAmount().currency().getCurrencyCode());
        document.setTransactionType(transaction.getTransactionType().name());
        document.setStatus(statusToString(transaction.getStatus()));
        document.setFailureReason(extractFailureReason(transaction.getStatus()));
        document.setSubmittedAt(transaction.getSubmittedAt());
        document.setLastUpdatedAt(transaction.getLastUpdatedAt());
        return document;
    }

    public static Transaction toDomain(TransactionDocument document) {
        return Transaction.initiate(
                document.getId(),
                document.getSourceAccountId(),
                document.getDestinationAccountId(),
                document.getAmount(),
                document.getCurrency(),
                document.getTransactionType()
        );
    }

    private static String statusToString(TransactionStatus status) {
        return switch (status) {
            case TransactionStatus.Pending p -> "PENDING";
            case TransactionStatus.Validated v -> "VALIDATED";
            case TransactionStatus.Clearing c -> "CLEARING";
            case TransactionStatus.Cleared c -> "CLEARED";
            case TransactionStatus.Failed f -> "FAILED";
            case TransactionStatus.Compensated c -> "COMPENSATED";
        };
    }

    private static String extractFailureReason(TransactionStatus status) {
        if (status instanceof TransactionStatus.Failed failed) {
            return failed.reason();
        }
        return null;
    }
}

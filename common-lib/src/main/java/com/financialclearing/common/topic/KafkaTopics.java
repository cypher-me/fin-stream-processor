package com.financialclearing.common.topic;

public interface KafkaTopics {

    interface Transaction {
        String INITIATED = "financial.clearing.transaction.initiated";
        String VALIDATED = "financial.clearing.transaction.validated";
        String VALIDATION_FAILED = "financial.clearing.transaction.failed";
        String VALIDATE_COMMAND = "financial.clearing.transaction.validate";
    }

    interface Account {
        String FUNDS_RESERVED = "financial.clearing.account.reserved";
        String RESERVATION_FAILED = "financial.clearing.account.reservation-failed";
        String RESERVATION_RELEASED = "financial.clearing.account.reservation-released";
        String RESERVE_COMMAND = "financial.clearing.account.reserve";
        String RELEASE_RESERVATION_COMMAND = "financial.clearing.account.release-reservation";
    }

    interface Clearing {
        String COMPLETED = "financial.clearing.clearing.completed";
        String FAILED = "financial.clearing.clearing.failed";
        String REVERTED = "financial.clearing.clearing.reverted";
        String PERFORM_COMMAND = "financial.clearing.clearing.perform";
        String REVERT_COMMAND = "financial.clearing.clearing.revert";
    }

    interface Reconciliation {
        String COMPLETED = "financial.clearing.reconciliation.completed";
        String FAILED = "financial.clearing.reconciliation.failed";
        String RECORD_COMMAND = "financial.clearing.reconciliation.record";
    }

    interface Notification {
        String SENT = "financial.clearing.notification.sent";
        String SEND_COMMAND = "financial.clearing.notification.send";
    }
}

package com.financialclearing.clearing.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ClearingRecordTest {

    @Test
    void initiatesWithPendingStatus() {
        ClearingRecord record = buildClearingRecord();
        assertThat(record.getStatus()).isEqualTo(ClearingStatus.PENDING);
    }

    @Test
    void transitionsToSettledAndRecordsSettlementTime() {
        ClearingRecord record = buildClearingRecord().markAsSettled();
        assertThat(record.getStatus()).isEqualTo(ClearingStatus.SETTLED);
        assertThat(record.getSettledAt()).isNotNull();
    }

    @Test
    void transitionsToFailedWithReason() {
        ClearingRecord record = buildClearingRecord().markAsFailed("Network timeout");
        assertThat(record.getStatus()).isEqualTo(ClearingStatus.FAILED);
        assertThat(record.getFailureReason()).isEqualTo("Network timeout");
    }

    @Test
    void revertsSettledRecord() {
        ClearingRecord record = buildClearingRecord().markAsSettled().revert();
        assertThat(record.getStatus()).isEqualTo(ClearingStatus.REVERTED);
    }

    private ClearingRecord buildClearingRecord() {
        return new ClearingRecord(
                "clr-001", "txn-001", "saga-001",
                "acc-source", "acc-dest",
                new BigDecimal("500.00"), "USD",
                ClearingMethod.INTERNAL_TRANSFER
        );
    }
}

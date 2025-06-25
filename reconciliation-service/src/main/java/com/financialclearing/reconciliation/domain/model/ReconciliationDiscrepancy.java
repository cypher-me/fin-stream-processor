package com.financialclearing.reconciliation.domain.model;

import java.math.BigDecimal;

public record ReconciliationDiscrepancy(
        DiscrepancyType type,
        String description,
        BigDecimal variance
) {}

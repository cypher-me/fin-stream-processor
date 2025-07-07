package com.financialclearing.clearing.application.service;

import com.financialclearing.clearing.domain.model.ClearingMethod;

public class ClearingMethodResolver {

    public ClearingMethod resolve(String sourceAccountId, String destinationAccountId) {
        if (sourceAccountId.startsWith(destinationAccountId.substring(0, 4))) {
            return ClearingMethod.INTERNAL_TRANSFER;
        }
        return ClearingMethod.SWIFT;
    }
}

package com.financialclearing.account.domain.port.inbound;

import com.financialclearing.account.domain.model.Account;

import java.math.BigDecimal;

public interface CreateAccountUseCase {
    Account createAccount(String ownerId, BigDecimal initialBalance, String currency);
}

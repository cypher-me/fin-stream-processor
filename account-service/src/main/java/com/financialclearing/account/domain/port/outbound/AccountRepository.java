package com.financialclearing.account.domain.port.outbound;

import com.financialclearing.account.domain.model.Account;

import java.util.Optional;

public interface AccountRepository {
    Account save(Account account);
    Optional<Account> findById(String accountId);
}

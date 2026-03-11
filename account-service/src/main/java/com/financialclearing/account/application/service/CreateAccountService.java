package com.financialclearing.account.application.service;

import com.financialclearing.account.domain.model.Account;
import com.financialclearing.account.domain.model.AccountId;
import com.financialclearing.account.domain.model.AccountStatus;
import com.financialclearing.account.domain.port.inbound.CreateAccountUseCase;
import com.financialclearing.account.domain.port.outbound.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CreateAccountService implements CreateAccountUseCase {

    private final AccountRepository accountRepository;

    public CreateAccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Account createAccount(String ownerId, BigDecimal initialBalance, String currency) {
        Account account = new Account(
                new AccountId(UUID.randomUUID().toString()),
                ownerId,
                initialBalance,
                currency,
                AccountStatus.ACTIVE
        );
        return accountRepository.save(account);
    }
}

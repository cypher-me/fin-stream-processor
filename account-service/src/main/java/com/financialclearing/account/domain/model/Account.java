package com.financialclearing.account.domain.model;

import com.financialclearing.common.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;

public class Account {

    private final AccountId accountId;
    private final String ownerId;
    private BigDecimal availableBalance;
    private BigDecimal reservedBalance;
    private final String currency;
    private AccountStatus status;
    private final Instant createdAt;
    private Instant lastUpdatedAt;

    public Account(AccountId accountId, String ownerId, BigDecimal availableBalance,
                   String currency, AccountStatus status) {
        this.accountId = accountId;
        this.ownerId = ownerId;
        this.availableBalance = availableBalance;
        this.reservedBalance = BigDecimal.ZERO;
        this.currency = currency;
        this.status = status;
        this.createdAt = Instant.now();
        this.lastUpdatedAt = Instant.now();
    }

    public Account reserveFunds(BigDecimal amount) {
        if (!hasSufficientAvailableBalance(amount)) {
            throw new InsufficientFundsException(
                    "Insufficient funds in account " + accountId.value() +
                    ". Available: " + availableBalance + ", Requested: " + amount);
        }
        availableBalance = availableBalance.subtract(amount);
        reservedBalance = reservedBalance.add(amount);
        lastUpdatedAt = Instant.now();
        return this;
    }

    public Account releaseFundsReservation(BigDecimal amount) {
        BigDecimal releaseAmount = amount.min(reservedBalance.max(BigDecimal.ZERO));
        reservedBalance = reservedBalance.subtract(releaseAmount);
        availableBalance = availableBalance.add(releaseAmount);
        lastUpdatedAt = Instant.now();
        return this;
    }

    public boolean hasSufficientAvailableBalance(BigDecimal amount) {
        return availableBalance.compareTo(amount) >= 0;
    }

    public AccountId getAccountId() { return accountId; }
    public String getOwnerId() { return ownerId; }
    public BigDecimal getAvailableBalance() { return availableBalance; }
    public BigDecimal getReservedBalance() { return reservedBalance; }
    public String getCurrency() { return currency; }
    public AccountStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUpdatedAt() { return lastUpdatedAt; }
}

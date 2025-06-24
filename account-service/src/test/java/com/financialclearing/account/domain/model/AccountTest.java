package com.financialclearing.account.domain.model;

import com.financialclearing.common.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    @Test
    void reservesFundsWhenSufficientBalanceExists() {
        Account account = buildAccountWithBalance("1000.00");
        account.reserveFunds(new BigDecimal("250.00"));
        assertThat(account.getAvailableBalance()).isEqualByComparingTo("750.00");
        assertThat(account.getReservedBalance()).isEqualByComparingTo("250.00");
    }

    @Test
    void throwsInsufficientFundsExceptionWhenBalanceIsInsufficient() {
        Account account = buildAccountWithBalance("100.00");
        assertThatThrownBy(() -> account.reserveFunds(new BigDecimal("200.00")))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void releasesFundsReservationAndRestoresAvailableBalance() {
        Account account = buildAccountWithBalance("500.00");
        account.reserveFunds(new BigDecimal("200.00"));
        account.releaseFundsReservation(new BigDecimal("200.00"));
        assertThat(account.getAvailableBalance()).isEqualByComparingTo("500.00");
        assertThat(account.getReservedBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void identifiesSufficientBalance() {
        Account account = buildAccountWithBalance("300.00");
        assertThat(account.hasSufficientAvailableBalance(new BigDecimal("300.00"))).isTrue();
        assertThat(account.hasSufficientAvailableBalance(new BigDecimal("300.01"))).isFalse();
    }

    private Account buildAccountWithBalance(String balance) {
        return new Account(
                new AccountId("acc-test"),
                "owner-001",
                new BigDecimal(balance),
                "USD",
                AccountStatus.ACTIVE
        );
    }
}

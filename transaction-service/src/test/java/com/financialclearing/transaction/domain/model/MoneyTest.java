package com.financialclearing.transaction.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void addsTwoMoneyValuesOfSameCurrency() {
        Money fifty = new Money(new BigDecimal("50.00"), USD);
        Money thirty = new Money(new BigDecimal("30.00"), USD);
        assertThat(fifty.add(thirty).amount()).isEqualByComparingTo("80.00");
    }

    @Test
    void subtractsTwoMoneyValuesOfSameCurrency() {
        Money hundred = new Money(new BigDecimal("100.00"), USD);
        Money forty = new Money(new BigDecimal("40.00"), USD);
        assertThat(hundred.subtract(forty).amount()).isEqualByComparingTo("60.00");
    }

    @Test
    void throwsWhenAddingDifferentCurrencies() {
        Money usd = new Money(new BigDecimal("10.00"), USD);
        Money eur = new Money(new BigDecimal("10.00"), EUR);
        assertThatThrownBy(() -> usd.add(eur)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void identifiesPositiveAmount() {
        assertThat(new Money(new BigDecimal("0.01"), USD).isPositive()).isTrue();
        assertThat(new Money(BigDecimal.ZERO, USD).isPositive()).isFalse();
    }

    @Test
    void comparesMoneyGreaterThan() {
        Money large = new Money(new BigDecimal("200.00"), USD);
        Money small = new Money(new BigDecimal("100.00"), USD);
        assertThat(large.isGreaterThan(small)).isTrue();
        assertThat(small.isGreaterThan(large)).isFalse();
    }
}

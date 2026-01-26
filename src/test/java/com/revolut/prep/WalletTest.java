package com.revolut.prep;

import com.revolut.prep.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.UUID;

// Static imports make the code readable (Fluent Interface)
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WalletTest {

    @Test
    void shouldDepositMoneySuccessfully() {
        // Given
        Wallet wallet = new Wallet(UUID.randomUUID(), "USD");
        Money deposit = new Money(new BigDecimal("100"), "USD");

        // When
        wallet.deposit(deposit);

        // Then
        assertThat(wallet.getBalance().amount()).isEqualByComparingTo("100");
    }

    @Test
    void shouldWithdrawMoneySuccessfully() {
        // Given
        Wallet wallet = new Wallet(UUID.randomUUID(), "EUR");
        wallet.deposit(new Money(new BigDecimal("50"), "EUR"));

        // When
        wallet.withdraw(new Money(new BigDecimal("20"), "EUR"));

        // Then
        assertThat(wallet.getBalance().amount()).isEqualByComparingTo("30");
    }

    @Test
    void shouldThrowException_WhenInsufficientFunds() {
        Wallet wallet = new Wallet(UUID.randomUUID(), "USD");
        // Balance is 0
        Money withdrawAmount = new Money(new BigDecimal("10"), "USD");

        // When/Then
        assertThatThrownBy(() -> wallet.withdraw(withdrawAmount))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessage("Insufficient funds");
    }

    @Test
    void shouldThrowException_WhenCurrencyMismatch() {
        Wallet wallet = new Wallet(UUID.randomUUID(), "USD");
        Money euros = new Money(new BigDecimal("10"), "EUR");

        assertThatThrownBy(() -> wallet.deposit(euros))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
    }
}
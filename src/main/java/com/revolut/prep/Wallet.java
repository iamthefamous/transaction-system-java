package com.revolut.prep;

import java.util.UUID;

public class Wallet {
    private final UUID id;
    private Money balance;

    public Wallet(UUID id, String currency) {
        this.id = id;
        this.balance = Money.zero(currency);
    }

    public Money getBalance() {
        return balance;
    }

    public void deposit(Money amount) {
        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(Money amount) {
        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (!this.balance.isGreaterThanOrEqual(amount)) {
            throw new InsufficientFundsException("Insufficient funds");
        }
        this.balance = this.balance.subtract(amount);
    }
}

package com.revolut.prep;

import com.revolut.prep.exception.InsufficientFundsException;

import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class Wallet {
    private final UUID id;
    private Money balance;
    private long version ;

    private final ReentrantLock lock = new ReentrantLock();

    public Wallet(UUID id, String currency) {
        this.id = id;
        this.balance = Money.zero(currency);
        this.version = 0;
    }

    public Money getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public void incrementVersion() {
        this.version ++;
    }

    public void deposit(Money amount) {
        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        lock.lock();
        try {
            this.balance = this.balance.add(amount);
        } finally {
            lock.unlock();
        }
    }
    public void withdraw(Money amount) {
        if (amount.amount().signum() <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (!this.balance.isGreaterThanOrEqual(amount)) {
            throw new InsufficientFundsException("Insufficient funds");
        }

        lock.lock();
        try {
            this.balance = this.balance.subtract(amount);
        } finally{
            lock.unlock();
        }
    }

    public long getVersion(){
        return version;
    }
    public UUID getId() {
        return id;
    }
}

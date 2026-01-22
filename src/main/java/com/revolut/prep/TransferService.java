package com.revolut.prep;

import java.util.UUID;

public final class TransferService {
    private final WalletRepository repository;

    public TransferService(WalletRepository repository) {
        this.repository = repository;
    }

    public void transfer(UUID fromID, UUID toID, Money amount) {
        if (fromID.equals(toID)) {
            throw new IllegalArgumentException("Cannot Transfer to the same account");
        }

        Wallet sender = repository.findByID(fromID).
                orElseThrow(() -> new IllegalArgumentException("Sender Not Found"));

        Wallet receiver = repository.findByID(toID)
                .orElseThrow(() -> new IllegalArgumentException("Receiver Not Found"));

        sender.withdraw(amount);
        receiver.deposit(amount);

        repository.save(sender);
        repository.save(receiver);
    }
}

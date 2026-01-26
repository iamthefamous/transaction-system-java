package com.revolut.prep;

import java.util.IdentityHashMap;
import java.util.UUID;

public final class TransferService {
    private final WalletRepository repository;
    private final IdempotencyRepository idempotencyRepository;

    public TransferService(WalletRepository repository, IdempotencyRepository idempotencyRepository) {
        this.repository = repository;
        this.idempotencyRepository =idempotencyRepository;
    }

    public void transfer(UUID requestId, UUID fromID, UUID toID, Money amount) {
        if (idempotencyRepository.contains(requestId)) {
            System.out.println("Duplicate request detected" + requestId);
            return;
        }

        if (fromID.equals(toID)) {
            throw new IllegalArgumentException("Cannot Transfer to the same account");
        }

        Wallet sender = repository.findById(fromID).
                orElseThrow(() -> new IllegalArgumentException("Sender Not Found"));

        Wallet receiver = repository.findById(toID)
                .orElseThrow(() -> new IllegalArgumentException("Receiver Not Found"));

        sender.withdraw(amount);
        receiver.deposit(amount);

        repository.save(sender);
        repository.save(receiver);

        idempotencyRepository.save(requestId);
    }
}

package com.revolut.prep;

import com.revolut.prep.exception.OptimisticLockingException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryWalletRepository implements WalletRepository{
    private final Map<UUID, Wallet> database = new ConcurrentHashMap<>();

    @Override
    public Optional<Wallet> findById(UUID id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public void save(Wallet wallet) {
        Wallet existing = database.get(wallet.getId());

        if (existing != null) {
            if (existing.getVersion() != wallet.getVersion()) {
                throw new OptimisticLockingException(
                       "Row was updated by another transaction. Expected v" + wallet.getVersion()
                        + " but found v" + existing.getVersion()
                );
            }
        }

        wallet.incrementVersion();
        database.put(wallet.getId(), wallet);
    }
}

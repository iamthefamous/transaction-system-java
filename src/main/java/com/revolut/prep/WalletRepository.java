package com.revolut.prep;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {
    Optional<Wallet> findByID(UUID id);

    void save(Wallet wallet);
}

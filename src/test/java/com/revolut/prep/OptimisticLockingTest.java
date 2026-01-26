package com.revolut.prep;

import com.revolut.prep.exception.OptimisticLockingException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class OptimisticLockingTest {
    @Test
    void shouldThrowException_WhenVersionsDoNotMatch(){
        InMemoryWalletRepository repository = new InMemoryWalletRepository();
        UUID id = UUID.randomUUID();
        Wallet wallet = new Wallet(id, "USD");

        repository.save(wallet);

        Wallet user1Copy = repository.findById(id).get();
        Wallet user2Copy = repository.findById(id).get();

        user1Copy.incrementVersion();
        repository.save(user1Copy);

        assertThatThrownBy(() -> repository.save(user2Copy))
                .isInstanceOf(OptimisticLockingException.class)
                .hasMessageContaining("Row was updated by another transaction");
    }
}

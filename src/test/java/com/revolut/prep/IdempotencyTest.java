package com.revolut.prep;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

class IdempotencyTest {
    @Test
    void shouldProcessTransferOnlyOnce_WhenDuplicateRequestReceived() {
        // Given
        WalletRepository walletRepo = mock(WalletRepository.class);
        IdempotencyRepository idempotencyRepo = new IdempotencyRepository();
        TransferService service = new TransferService(walletRepo, idempotencyRepo);

        UUID requestId = UUID.randomUUID();
        UUID fromId = UUID.randomUUID();
        UUID toId = UUID.randomUUID();
        Money money = new Money(new BigDecimal("10.1"), "USD");

        // Mock wallets
        Wallet sender = new Wallet(fromId, "USD");
        sender.deposit(new Money(new BigDecimal("100"), "USD"));
        Wallet receiver = new Wallet(toId, "USD");

        when(walletRepo.findById(fromId)).thenReturn(Optional.of(sender));
        when(walletRepo.findById(toId)).thenReturn(Optional.of(receiver));

        service.transfer(requestId, fromId, toId, money);
        service.transfer(requestId, fromId, toId, money);

        verify(walletRepo, times(1)).save(sender);
        verify(walletRepo, times(1)).save(receiver);
    }
}

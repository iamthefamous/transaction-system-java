package com.revolut.prep;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private WalletRepository repository;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldTransferMoneySuccessfully() {
        UUID senderID = UUID.randomUUID();
        UUID receiverID = UUID.randomUUID();

        Wallet sender = new Wallet(senderID, "USD");
        sender.deposit(new Money(new BigDecimal("100"), "USD"));

        Wallet receiver = new Wallet(receiverID, "USD");

        when(repository.findByID(senderID)).thenReturn(Optional.of(sender));
        when(repository.findByID(receiverID)).thenReturn(Optional.of(receiver));

        transferService.transfer(senderID, receiverID, new Money(new BigDecimal("20"), "USD"));


        assertThat(sender.getBalance().amount()).isEqualByComparingTo("80");
        assertThat(receiver.getBalance().amount()).isEqualByComparingTo("20");

        verify(repository).save(sender);
        verify(repository).save(receiver);
    }

    @Test
    void shouldFail_WhenSenderAndReceiverAreSame() {
        UUID id = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100"), "USD");

        assertThatThrownBy(() -> transferService.transfer(id, id, amount))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot Transfer to the same account");
    }
}

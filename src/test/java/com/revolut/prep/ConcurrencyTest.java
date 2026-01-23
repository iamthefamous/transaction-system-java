package com.revolut.prep;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ConcurrencyTest {

    @Test
    void shouldHandleConcurrencyDeposits() throws InterruptedException {
        Wallet wallet = new Wallet(UUID.randomUUID(), "USD");
        int threadCount = 1000;

        ExecutorService executor = Executors.newFixedThreadPool(1000);

        CountDownLatch latch = new CountDownLatch(1);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() ->  {
               try {
                   latch.await();
                   wallet.deposit(new Money(new BigDecimal("1"), "USD"));
               } catch (InterruptedException e) {
                   Thread.currentThread().interrupt();
               }
            });
        }

        latch.countDown();

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        assertThat(wallet.getBalance().amount()).isEqualByComparingTo(String.valueOf(threadCount));
    }
}

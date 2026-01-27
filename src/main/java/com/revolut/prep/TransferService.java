package com.revolut.prep;

import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.Logger;

import java.util.UUID;

public final class TransferService {
    private static final Logger log = (Logger) LoggerFactory.getLogger(TransferService.class);

    private final WalletRepository repository;
    private final IdempotencyRepository idempotencyRepository;

    public TransferService(WalletRepository repository, IdempotencyRepository idempotencyRepository) {
        this.repository = repository;
        this.idempotencyRepository =idempotencyRepository;
    }

    public void transfer(UUID requestId, UUID fromID, UUID toID, Money amount) {

        MDC.put("requestId", requestId.toString());

        try {
            log.info("Starting transfer from {} to {}", fromID, toID);
            if (idempotencyRepository.contains(requestId)) {
                log.warn("Duplicate request detected. Skipping.");
                return;
            }

            Wallet sender = repository.findById(fromID)
                    .orElseThrow(() -> {
                        log.warn("Sender not found {}", fromID);
                        return new IllegalArgumentException("Sender Not Found");
                    });

            Wallet receiver = repository.findById(toID)
                    .orElseThrow(() -> {
                        log.warn("Receiver not found {}", toID);
                        return new IllegalArgumentException("Receiver Not Found");
                    });
            if (fromID.equals(toID)) {
                log.warn("Self transfer attempt");
                throw new IllegalArgumentException("Cannot Transfer to the same account");
            }

            sender.withdraw(amount);
            receiver.deposit(amount);

            repository.save(sender);
            repository.save(receiver);

            idempotencyRepository.save(requestId);
            log.info("Transfer Completed Successfully");
        } catch (Exception e) {
            log.error("Transfer failed", e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}

package com.revolut.prep;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class IdempotencyRepository {
    private final Map<UUID, Boolean> processedRequests = new ConcurrentHashMap<>();

    public boolean contains(UUID requestId) {
        return processedRequests.containsKey(requestId);
    }

    public void save(UUID requestId) {
        processedRequests.put(requestId, true);
    }
}

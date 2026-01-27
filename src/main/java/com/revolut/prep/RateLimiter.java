package com.revolut.prep;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.awt.*;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiter {
    private static final Logger log = (Logger) LoggerFactory.getLogger(RateLimiter.class);

    private final int maxRequests;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests) {
        this.maxRequests = maxRequests;
    }

    public boolean allow(String ip) {

        MDC.put("Ip", ip);

        try {
            log.info("Creating window");
            long now = Instant.now().getEpochSecond() / 60;

            Window window = windows.compute(ip, (key, existingWindow) -> {
                if (existingWindow == null || existingWindow.timestamp != now) {
                    log.info("Created new window");
                    return new Window(now);
                }
                log.info("Returned exiting window");
                return existingWindow;
            });

            if (window.counter.incrementAndGet() > maxRequests) {
                return false;
            }
        }catch (Exception e) {
            log.error("Error creating a window", e);
        } finally {
            MDC.clear();
        }
        return true;
    }

    private static class Window {
        final long timestamp;
        final AtomicInteger counter = new AtomicInteger();

        Window(long timestamp) {
            this.timestamp = timestamp;
        }

    }
}

package com.revolut.prep;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterTest {
    @Test
    void shouldBlockAfterLimitReached() {
        RateLimiter limiter = new RateLimiter(2);
        String ip = "127.0.0.1";

        assertThat(limiter.allow(ip)).isTrue();
        assertThat(limiter.allow(ip)).isTrue();
        assertThat(limiter.allow(ip)).isFalse();
    }
}

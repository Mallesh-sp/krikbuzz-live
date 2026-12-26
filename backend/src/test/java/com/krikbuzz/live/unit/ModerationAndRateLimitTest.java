package com.krikbuzz.live.unit;

import com.krikbuzz.live.service.LocalModerationFilter;
import com.krikbuzz.live.service.SlidingWindowRateLimiter;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class ModerationAndRateLimitTest {

    @Test
    void localFilterBlocksAbusiveTextAndAllowsCleanText() {
        LocalModerationFilter filter = new LocalModerationFilter();
        assertTrue(filter.isAbusive("You are such an idiot!"));
        assertFalse(filter.isAbusive("Great batting by Kohli today!"));
    }

    @Test
    void rateLimiterEnforcesFiveRequestsPerTenSeconds() {
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter();
        String key = "chat:user1";
        Duration window = Duration.ofSeconds(10);

        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.tryAcquire(key, 5, window), "Request " + (i + 1) + " should pass");
        }
        assertFalse(limiter.tryAcquire(key, 5, window), "6th request within 10s must be rejected (429)");
    }
}

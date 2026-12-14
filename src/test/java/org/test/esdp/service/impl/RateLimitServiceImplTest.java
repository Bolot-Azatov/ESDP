package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;

class RateLimitServiceImplTest {

    private RateLimitServiceImpl rateLimitService;

    private static final Duration WINDOW =
            Duration.ofMinutes(15);

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitServiceImpl();
    }

    @Test
    void shouldAllowRequestsWithinLimit() {

        String key = "login:test@example.com";

        for (int i = 0; i < 5; i++) {
            assertTrue(
                    rateLimitService.tryAcquire(key, 5, WINDOW)
            );
        }
    }

    @Test
    void shouldBlockRequestWhenLimitExceeded() {

        String key = "login:test@example.com";

        for (int i = 0; i < 5; i++) {
            rateLimitService.tryAcquire(key, 5, WINDOW);
        }

        assertFalse(
                rateLimitService.tryAcquire(key, 5, WINDOW)
        );
    }

    @Test
    void shouldKeepDifferentKeysIndependent() {

        String firstKey = "contacts:192.0.2.1";
        String secondKey = "contacts:192.0.2.2";

        rateLimitService.tryAcquire(firstKey, 1, WINDOW);

        assertFalse(
                rateLimitService.tryAcquire(firstKey, 1, WINDOW)
        );

        assertTrue(
                rateLimitService.tryAcquire(secondKey, 1, WINDOW)
        );
    }

    @Test
    void shouldRecordFailedLoginAttempts() {

        String key = "login:test@example.com";

        for (int i = 0; i < 5; i++) {
            rateLimitService.recordAttempt(key, WINDOW);
        }

        assertTrue(
                rateLimitService.isBlocked(key, 5, WINDOW)
        );
    }

    @Test
    void shouldReturnRemainingSeconds() {

        String key = "forgot-password:test@example.com";

        Duration window = Duration.ofMinutes(1);

        rateLimitService.tryAcquire(key, 1, window);

        long remainingSeconds =
                rateLimitService.getRemainingSeconds(key, window);

        assertTrue(remainingSeconds > 0);
        assertTrue(remainingSeconds <= 60);
    }

    @Test
    void shouldResetAttempts() {

        String key = "login:test@example.com";

        rateLimitService.tryAcquire(key, 1, WINDOW);

        assertTrue(
                rateLimitService.isBlocked(key, 1, WINDOW)
        );

        rateLimitService.reset(key);

        assertFalse(
                rateLimitService.isBlocked(key, 1, WINDOW)
        );
    }

    @Test
    void shouldNotBlockUnknownKey() {

        assertFalse(
                rateLimitService.isBlocked(
                        "unknown",
                        5,
                        WINDOW
                )
        );
    }

    @Test
    void shouldAllowMultipleRules() {

        assertDoesNotThrow(() ->
                rateLimitService.acquireAll(
                        new RateLimitService.Rule(
                                "minute", 1, Duration.ofMinutes(1)
                        ),
                        new RateLimitService.Rule(
                                "hour", 5, Duration.ofHours(1)
                        )
                )
        );
    }

    @Test
    void shouldRejectRepeatedRequestWithinMinute() {

        RateLimitService.Rule rule =
                new RateLimitService.Rule(
                        "forgot:minute:test@example.com",
                        1,
                        Duration.ofMinutes(1)
                );

        rateLimitService.acquireAll(rule);

        assertThrows(
                RateLimitExceededException.class,
                () -> rateLimitService.acquireAll(rule)
        );
    }

    @Test
    void shouldNotConsumeOtherLimitWhenRequestIsRejected() {

        RateLimitService.Rule minute =
                new RateLimitService.Rule(
                        "minute", 1, Duration.ofMinutes(1)
                );

        RateLimitService.Rule hour =
                new RateLimitService.Rule(
                        "hour", 2, Duration.ofHours(1)
                );

        rateLimitService.acquireAll(minute, hour);

        assertThrows(
                RateLimitExceededException.class,
                () -> rateLimitService.acquireAll(minute, hour)
        );

        assertFalse(
                rateLimitService.isBlocked(
                        "hour", 2, Duration.ofHours(1)
                )
        );
    }

    @Test
    void shouldBlockSixthContactRequest() {

        RateLimitService.Rule rule =
                new RateLimitService.Rule(
                        "contacts:ip:192.0.2.1",
                        5,
                        Duration.ofHours(1)
                );

        for (int i = 0; i < 5; i++) {
            rateLimitService.acquireAll(rule);
        }

        assertThrows(
                RateLimitExceededException.class,
                () -> rateLimitService.acquireAll(rule)
        );
    }

    @Test
    void shouldKeepDifferentActionsIndependent() {

        RateLimitService.Rule contacts =
                new RateLimitService.Rule(
                        "contacts:ip:192.0.2.1",
                        1,
                        Duration.ofHours(1)
                );

        RateLimitService.Rule corporate =
                new RateLimitService.Rule(
                        "corporate-request:ip:192.0.2.1",
                        1,
                        Duration.ofHours(1)
                );

        rateLimitService.acquireAll(contacts);

        assertDoesNotThrow(
                () -> rateLimitService.acquireAll(corporate)
        );
    }

    @Test
    void shouldKeepStorageBounded() {
        RateLimitServiceImpl limited = new RateLimitServiceImpl(100);

        for (int i = 0; i < 1000; i++) {
            limited.recordAttempt("key:" + i, WINDOW);
        }

        assertEquals(100, limited.size());
        assertTrue(limited.isBlocked("key:999", 1, WINDOW));
        assertFalse(limited.isBlocked("key:0", 1, WINDOW));
    }

    @Test
    void longKeyIsBoundedAndStillRateLimited() {
        String huge = "login:" + "x".repeat(5000);
        rateLimitService.acquireAll(new RateLimitService.Rule(huge, 1, WINDOW));
        assertThrows(RateLimitExceededException.class,
                () -> rateLimitService.acquireAll(new RateLimitService.Rule(huge, 1, WINDOW)));
    }

    @Test
    void concurrentRequestsRespectSameLimit() throws Exception {
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(8);
        try {
            java.util.List<java.util.concurrent.Callable<Boolean>> tasks = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                tasks.add(() -> {
                    try {
                        rateLimitService.acquireAll(new RateLimitService.Rule("same-ip", 5, WINDOW));
                        return true;
                    } catch (RateLimitExceededException ex) {
                        return false;
                    }
                });
            }
            int accepted = 0;
            for (java.util.concurrent.Future<Boolean> future : pool.invokeAll(tasks)) {
                if (future.get()) accepted++;
            }
            assertEquals(5, accepted);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void shouldReleaseOneAttempt() {
        rateLimitService.recordAttempt("ip", WINDOW);
        rateLimitService.recordAttempt("ip", WINDOW);

        rateLimitService.release("ip");

        assertFalse(rateLimitService.isBlocked("ip", 2, WINDOW));
        assertTrue(rateLimitService.isBlocked("ip", 1, WINDOW));

        rateLimitService.release("ip");

        assertFalse(rateLimitService.isBlocked("ip", 1, WINDOW));
    }
}

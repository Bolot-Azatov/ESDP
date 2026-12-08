package org.test.esdp.service;

import java.time.Duration;

public interface RateLimitService {

    boolean tryAcquire(String key, int limit, Duration window);

    boolean isBlocked(String key, int limit, Duration window);

    void recordAttempt(String key, Duration window);

    long getRemainingSeconds(String key, Duration window);

    void reset(String key);

    void release(String key);

    void acquireAll(Rule... rules);

    record Rule(String key, int limit, Duration window) {
    }
}
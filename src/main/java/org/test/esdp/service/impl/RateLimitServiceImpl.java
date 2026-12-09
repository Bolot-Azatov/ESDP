package org.test.esdp.service.impl;

import org.springframework.stereotype.Service;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;

import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class RateLimitServiceImpl implements RateLimitService {

    static final int DEFAULT_MAX_KEYS = 10_000;

    private final Map<String, Attempt> attempts;

    public RateLimitServiceImpl() {
        this(DEFAULT_MAX_KEYS);
    }

    RateLimitServiceImpl(int maxKeys) {
        this.attempts = new BoundedMap(maxKeys);
    }

    private static class Attempt {

        private int count;
        private final long expiresAt;

        private Attempt(int count, long expiresAt) {
            this.count = count;
            this.expiresAt = expiresAt;
        }
    }

    private static class BoundedMap extends LinkedHashMap<String, Attempt> {

        private final int maxKeys;

        private BoundedMap(int maxKeys) {
            super(16, 0.75f, true);
            this.maxKeys = maxKeys;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Attempt> eldest) {
            return size() > maxKeys;
        }
    }

    @Override
    public synchronized boolean tryAcquire(
            String key,
            int limit,
            Duration window
    ) {
        long now = System.currentTimeMillis();

        removeExpiredAttempts(now);

        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            attempts.put(
                    key,
                    new Attempt(1, now + window.toMillis())
            );

            return true;
        }

        if (attempt.count >= limit) {
            return false;
        }

        attempt.count++;

        return true;
    }

    @Override
    public synchronized boolean isBlocked(
            String key,
            int limit,
            Duration window
    ) {
        long now = System.currentTimeMillis();

        removeExpiredAttempts(now);

        Attempt attempt = attempts.get(key);

        return attempt != null && attempt.count >= limit;
    }

    @Override
    public synchronized void recordAttempt(
            String key,
            Duration window
    ) {
        long now = System.currentTimeMillis();

        removeExpiredAttempts(now);

        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            attempts.put(
                    key,
                    new Attempt(1, now + window.toMillis())
            );
        } else {
            attempt.count++;
        }
    }

    @Override
    public synchronized long getRemainingSeconds(
            String key,
            Duration window
    ) {
        long now = System.currentTimeMillis();

        removeExpiredAttempts(now);

        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            return 0;
        }

        long remainingMillis = attempt.expiresAt - now;

        return Math.max(0, (remainingMillis + 999) / 1000);
    }

    @Override
    public synchronized void reset(String key) {
        attempts.remove(key);
    }

    @Override
    public synchronized void release(String key) {
        Attempt attempt = attempts.get(key);

        if (attempt == null) {
            return;
        }

        if (attempt.count <= 1) {
            attempts.remove(key);
        } else {
            attempt.count--;
        }
    }

    synchronized int size() {
        return attempts.size();
    }

    private void removeExpiredAttempts(long now) {
        Iterator<Map.Entry<String, Attempt>> iterator = attempts.entrySet().iterator();

        while (iterator.hasNext()) {
            if (iterator.next().getValue().expiresAt <= now) {
                iterator.remove();
            }
        }
    }

    @Override
    public synchronized void acquireAll(Rule... rules) {

        long remainingSeconds = 0;

        for (Rule rule : rules) {
            if (isBlocked(rule.key(), rule.limit(), rule.window())) {
                remainingSeconds = Math.max(
                        remainingSeconds,
                        getRemainingSeconds(rule.key(), rule.window())
                );
            }
        }

        if (remainingSeconds > 0) {
            throw new RateLimitExceededException(remainingSeconds);
        }

        for (Rule rule : rules) {
            recordAttempt(rule.key(), rule.window());
        }
    }
}

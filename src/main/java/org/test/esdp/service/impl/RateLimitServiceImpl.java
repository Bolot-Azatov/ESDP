package org.test.esdp.service.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.springframework.stereotype.Service;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.util.RateLimitKeys;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class RateLimitServiceImpl implements RateLimitService {

    static final int DEFAULT_MAX_KEYS = 10_000;
    private static final int LOCK_COUNT = 64;
    private final Cache<String, Attempt> attempts;
    private final ReentrantLock[] locks = new ReentrantLock[LOCK_COUNT];

    private static final class Attempt {
        private int count;
        private final long expiresAt;

        private Attempt(long expiresAt) {
            this.count = 1;
            this.expiresAt = expiresAt;
        }
    }

    public RateLimitServiceImpl() {
        this(DEFAULT_MAX_KEYS);
    }

    RateLimitServiceImpl(int maxKeys) {
        for (int i = 0; i < locks.length; i++) {
            locks[i] = new ReentrantLock();
        }
        attempts = Caffeine.newBuilder()
                .maximumSize(maxKeys)
                .expireAfter(new Expiry<String, Attempt>() {
                    @Override
                    public long expireAfterCreate(String key, Attempt attempt, long currentTime) {
                        return TimeUnit.MILLISECONDS.toNanos(
                                Math.max(1L, attempt.expiresAt - System.currentTimeMillis()));
                    }

                    @Override
                    public long expireAfterUpdate(String key, Attempt attempt,
                                                  long currentTime, long currentDuration) {
                        return currentDuration;
                    }

                    @Override
                    public long expireAfterRead(String key, Attempt attempt,
                                                long currentTime, long currentDuration) {
                        return currentDuration;
                    }
                })
                .build();
    }

    private String safeKey(String key) {
        return RateLimitKeys.boundedKey(key);
    }

    private int stripe(String key) {
        return (key.hashCode() & Integer.MAX_VALUE) % LOCK_COUNT;
    }

    private Attempt current(String key, long now) {
        Attempt attempt = attempts.getIfPresent(key);
        if (attempt != null && attempt.expiresAt <= now) {
            attempts.invalidate(key);
            return null;
        }
        return attempt;
    }

    private void record(String key, Duration window, long now) {
        Attempt attempt = current(key, now);
        if (attempt == null) {
            attempts.put(key, new Attempt(now + window.toMillis()));
        } else {
            attempt.count++;
        }
    }

    @Override
    public boolean tryAcquire(String rawKey, int limit, Duration window) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            long now = System.currentTimeMillis();
            Attempt attempt = current(key, now);
            if (attempt != null && attempt.count >= limit) {
                return false;
            }
            record(key, window, now);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean isBlocked(String rawKey, int limit, Duration window) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            Attempt attempt = current(key, System.currentTimeMillis());
            return attempt != null && attempt.count >= limit;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void recordAttempt(String rawKey, Duration window) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            record(key, window, System.currentTimeMillis());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public long getRemainingSeconds(String rawKey, Duration window) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            long now = System.currentTimeMillis();
            Attempt attempt = current(key, now);
            return attempt == null ? 0 : Math.max(0, (attempt.expiresAt - now + 999) / 1000);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void reset(String rawKey) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            attempts.invalidate(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void release(String rawKey) {
        String key = safeKey(rawKey);
        ReentrantLock lock = locks[stripe(key)];
        lock.lock();
        try {
            Attempt attempt = current(key, System.currentTimeMillis());
            if (attempt != null) {
                if (attempt.count <= 1) {
                    attempts.invalidate(key);
                } else {
                    attempt.count--;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void acquireAll(Rule... rules) {
        if (rules == null || rules.length == 0) {
            return;
        }
        String[] keys = new String[rules.length];
        int[] stripes = new int[rules.length];
        for (int i = 0; i < rules.length; i++) {
            keys[i] = safeKey(rules[i].key());
            stripes[i] = stripe(keys[i]);
        }
        int[] ordered = Arrays.stream(stripes).distinct().sorted().toArray();
        for (int index : ordered) {
            locks[index].lock();
        }
        try {
            long now = System.currentTimeMillis();
            long remaining = 0;
            for (int i = 0; i < rules.length; i++) {
                Attempt attempt = current(keys[i], now);
                if (attempt != null && attempt.count >= rules[i].limit()) {
                    remaining = Math.max(remaining,
                            (attempt.expiresAt - now + 999) / 1000);
                }
            }
            if (remaining > 0) {
                throw new RateLimitExceededException(remaining);
            }
            for (int i = 0; i < rules.length; i++) {
                record(keys[i], rules[i].window(), now);
            }
        } finally {
            for (int i = ordered.length - 1; i >= 0; i--) {
                locks[ordered[i]].unlock();
            }
        }
    }

    int size() {
        attempts.cleanUp();
        return Math.toIntExact(attempts.estimatedSize());
    }
}

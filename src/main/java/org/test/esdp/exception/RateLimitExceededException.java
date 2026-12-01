package org.test.esdp.exception;

public class RateLimitExceededException extends RuntimeException {

    private final long remainingSeconds;

    public RateLimitExceededException(long remainingSeconds) {
        super("Rate limit exceeded");
        this.remainingSeconds = remainingSeconds;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public long getRemainingMinutes() {
        return Math.max(1, (remainingSeconds + 59) / 60);
    }
}
package org.test.esdp.util;

public final class LogMasks {

    private static final int VISIBLE_CHARS = 3;
    private static final String MASK = "...";

    private LogMasks() {
    }

    public static String maskToken(String token) {
        if (token == null || token.length() <= VISIBLE_CHARS) {
            return MASK;
        }
        return token.substring(0, VISIBLE_CHARS) + MASK;
    }
}
package org.test.esdp.util;

public final class LogMasks {

    private static final int VISIBLE_CHARS = 3;
    private static final String MASK = "...";

    private LogMasks() {
    }

    /**
     * Removes the email local part from logs; malformed input is never logged verbatim.
     * Example: student@test.local -> s***@test.local
     */
    public static String maskEmail(String email) {
        if (email == null) {
            return "***";
        }
        String value = email.trim();
        int at = value.indexOf('@');
        if (at < 1 || at != value.lastIndexOf('@') || at == value.length() - 1) {
            return "***";
        }
        String local = value.substring(0, at);
        String domain = value.substring(at + 1);
        if (local.length() > 64 || domain.length() > 253
                || !local.matches("[A-Za-z0-9._%+\\-]+")
                || !domain.matches("[A-Za-z0-9.-]+")) {
            return "***";
        }
        return local.charAt(0) + "***@" + domain;
    }

    public static String maskToken(String token) {
        if (token == null || token.length() <= VISIBLE_CHARS) {
            return MASK;
        }
        return token.substring(0, VISIBLE_CHARS) + MASK;
    }
}
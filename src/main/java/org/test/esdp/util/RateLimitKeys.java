package org.test.esdp.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/** Keeps email addresses out of rate-limit keys and bounds their size. */
public final class RateLimitKeys {
    private RateLimitKeys() { }

    public static String emailFingerprint(String email) {
        String normalized = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        return sha256(normalized);
    }

    public static String clientIp(String clientIp) {
        if (clientIp == null || clientIp.isBlank()) {
            return "unknown";
        }
        String ip = clientIp.trim();
        return ip.length() <= 64 ? ip : sha256(ip);
    }

    public static String boundedKey(String key) {
        if (key == null) {
            return "null";
        }
        return key.length() <= 256 ? key : "sha256:" + sha256(key);
    }

    private static String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}

package org.test.esdp.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RateLimitKeysTest {
    @Test
    void normalizedEmailHasSameFingerprintWithoutPersonalData() {
        String hash = RateLimitKeys.emailFingerprint(" STUDENT@Test.Local ");
        assertEquals(hash, RateLimitKeys.emailFingerprint("student@test.local"));
        assertFalse(hash.contains("@"));
        assertEquals(64, hash.length());
    }

    @Test
    void longKeyIsHashedToFixedLength() {
        String key = RateLimitKeys.boundedKey("a".repeat(10000));
        assertEquals(71, key.length());
        assertTrue(key.startsWith("sha256:"));
    }
}

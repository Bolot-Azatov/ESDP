package org.test.esdp.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LogMasksTest {

    @Test
    void maskTokenKeepsFirstThreeChars() {
        String token = "a1b2c3d4-e5f6-7890-abcd-ef1234567890";

        String masked = LogMasks.maskToken(token);

        assertEquals("a1b...", masked);
        assertFalse(masked.contains("c3d4"));
    }

    @Test
    void maskTokenReturnsOnlyDotsForNull() {
        assertEquals("...", LogMasks.maskToken(null));
    }

    @Test
    void maskTokenReturnsOnlyDotsForShortToken() {
        assertEquals("...", LogMasks.maskToken("ab"));
        assertEquals("...", LogMasks.maskToken("abc"));
    }
}
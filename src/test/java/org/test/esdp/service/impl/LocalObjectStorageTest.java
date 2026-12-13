package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalObjectStorageTest {

    @TempDir
    Path base;

    @Test
    void putsAndReadsFilesInsideBaseFolder() throws Exception {
        LocalObjectStorage storage = new LocalObjectStorage(base);

        storage.put("covers/a.png", new ByteArrayInputStream(new byte[]{1, 2}), 2, "image/png");

        assertTrue(storage.exists("covers/a.png"));
        assertArrayEquals(new byte[]{1, 2}, storage.get("covers/a.png").orElseThrow().getInputStream().readAllBytes());
        assertTrue(storage.get("covers/b.png").isEmpty());
        assertFalse(storage.isRemote());
    }

    @Test
    void refusesToOverwriteOrLeaveBaseFolder() throws Exception {
        LocalObjectStorage storage = new LocalObjectStorage(base);
        storage.put("covers/a.png", new ByteArrayInputStream(new byte[]{1}), 1, "image/png");

        assertThrows(IOException.class, () -> storage.put("covers/a.png", new ByteArrayInputStream(new byte[]{2}), 1, "image/png"));
        assertThrows(IOException.class, () -> storage.get("../outside.txt"));
        assertArrayEquals(new byte[]{1}, Files.readAllBytes(base.resolve("covers/a.png")));
    }
}

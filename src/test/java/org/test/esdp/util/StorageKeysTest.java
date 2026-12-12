package org.test.esdp.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StorageKeysTest {

    @Test
    void keepsSafeRelativePathsAndStripsUploadsPrefix() {
        assertEquals("materials/a.pdf", StorageKeys.normalize("materials/a.pdf"));
        assertEquals("covers/x.png", StorageKeys.normalize("/uploads/covers/x.png"));
        assertEquals("test.pdf", StorageKeys.normalize(" test.pdf "));
    }

    @Test
    void rejectsTraversalAbsoluteAndStrangePaths() {
        assertNull(StorageKeys.normalize("../pom.xml"));
        assertNull(StorageKeys.normalize("materials/../../x.pdf"));
        assertNull(StorageKeys.normalize("/etc/passwd"));
        assertNull(StorageKeys.normalize("materials\\\\a.pdf"));
        assertNull(StorageKeys.normalize("materials//a.pdf"));
        assertNull(StorageKeys.normalize("https://evil.com/a.pdf"));
        assertNull(StorageKeys.normalize(""));
        assertNull(StorageKeys.normalize(null));
    }

    @Test
    void contentTypeAndNamesComeFromExtension() {
        assertEquals("application/pdf", StorageKeys.contentType("products/a.PDF"));
        assertEquals("image/webp", StorageKeys.contentType("content/a.webp"));
        assertEquals("image/jpeg", StorageKeys.contentType("covers/a.jpeg"));
        assertEquals("application/octet-stream", StorageKeys.contentType("materials/notes"));
        assertEquals("a.pdf", StorageKeys.fileName("products/a.pdf"));
        assertEquals("", StorageKeys.extension("materials/.hidden"));
    }
}

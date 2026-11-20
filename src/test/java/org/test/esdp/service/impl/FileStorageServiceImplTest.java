package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class FileStorageServiceImplTest {
    @TempDir Path tempDir;
    private FileStorageServiceImpl storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorageServiceImpl(mock(MessageSource.class));
        ReflectionTestUtils.setField(storage, "uploadDir", tempDir.toString());
    }

    @Test
    void savesPdfUsingRandomNameInsideMaterials() throws Exception {
        MockMultipartFile pdf = file("lesson.pdf", "%PDF-1.7\ncontent".getBytes());
        String relative = storage.save(pdf, "materials");
        assertTrue(relative.matches("materials/[0-9a-f-]{36}\\.pdf"));
        assertTrue(Files.exists(tempDir.resolve(relative)));
    }

    @Test
    void blocksTraversalAndNonPdfMaterials() {
        assertThrows(ResponseStatusException.class, () -> storage.save(file("../x.pdf", "%PDF-1.7".getBytes()), "materials"));
        assertThrows(ResponseStatusException.class, () -> storage.save(file("image.png", new byte[]{(byte)137,'P','N','G',13,10,26,10}), "materials"));
        assertFalse(Files.exists(tempDir.resolve("x.pdf")));
    }

    @Test
    void rejectsFakePdfAndFilesOver20Mb() {
        assertThrows(ResponseStatusException.class, () -> storage.save(file("fake.pdf", "not a pdf".getBytes()), "materials"));
        byte[] huge = new byte[20 * 1024 * 1024 + 1];
        assertThrows(ResponseStatusException.class, () -> storage.save(file("huge.pdf", huge), "materials"));
    }

    private MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("file", name, "application/octet-stream", content);
    }
}

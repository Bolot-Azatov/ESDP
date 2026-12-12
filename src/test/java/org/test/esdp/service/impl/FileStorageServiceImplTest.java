package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.MessageSource;
import org.springframework.mock.web.MockMultipartFile;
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
        storage = new FileStorageServiceImpl(mock(MessageSource.class), new LocalObjectStorage(tempDir));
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

    @Test
    void savesContentImageInsideContentFolder() throws Exception {
        byte[] png = new byte[]{(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};
        String relative = storage.save(file("photo.PNG", png), "content");
        assertTrue(relative.matches("content/[0-9a-f-]{36}\\.png"));
        assertTrue(Files.exists(tempDir.resolve(relative)));
    }

    @Test
    void rejectsPdfAndImagesOver5MbInContent() {
        assertThrows(ResponseStatusException.class, () -> storage.save(file("doc.pdf", "%PDF-1.7".getBytes()), "content"));
        byte[] big = new byte[5 * 1024 * 1024 + 1];
        big[0] = (byte) 255;
        big[1] = (byte) 216;
        big[2] = (byte) 255;
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> storage.save(file("big.jpg", big), "content"));
        assertEquals(413, ex.getStatusCode().value());
    }

    @Test
    void savesPdfUsingRandomNameInsideProductsAndRejectsNonPdf() throws Exception {
        MockMultipartFile pdf = file("guide.pdf", "%PDF-1.7\ncontent".getBytes());
        String relative = storage.save(pdf, "products");
        assertTrue(relative.matches("products/[0-9a-f-]{36}\\.pdf"));
        assertTrue(Files.exists(tempDir.resolve(relative)));

        byte[] png = new byte[]{(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10};
        assertThrows(ResponseStatusException.class, () -> storage.save(file("cover.png", png), "products"));
    }

    @Test
    void loadsSavedFileByPathWithOrWithoutUploadsPrefix() throws Exception {
        byte[] png = new byte[]{(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10, 1, 2, 3, 4};
        String relative = storage.save(file("cover.png", png), "covers");

        assertArrayEquals(png, storage.load(relative).orElseThrow().getInputStream().readAllBytes());
        assertTrue(storage.load("/uploads/" + relative).isPresent());
    }

    @Test
    void loadReturnsEmptyForMissingOrUnsafePaths() throws Exception {
        Files.writeString(tempDir.getParent().resolve("secret.txt"), "secret");

        assertTrue(storage.load("materials/absent.pdf").isEmpty());
        assertTrue(storage.load("../secret.txt").isEmpty());
        assertTrue(storage.load("/etc/passwd").isEmpty());
        assertTrue(storage.load(null).isEmpty());
    }

    private MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("file", name, "application/octet-stream", content);
    }
}

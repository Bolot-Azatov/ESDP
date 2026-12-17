package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.ObjectStorage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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

    @Test
    void deleteRemovesFileInsideUploads() throws Exception {
        Path folder = Files.createDirectories(tempDir.resolve("products"));
        Path pdf = Files.write(folder.resolve("old.pdf"), "%PDF-1.7".getBytes());
        Path cover = Files.write(Files.createDirectories(tempDir.resolve("covers")).resolve("old.png"), new byte[]{1});

        storage.delete("products/old.pdf");
        storage.delete("/uploads/covers/old.png");

        assertFalse(Files.exists(pdf));
        assertFalse(Files.exists(cover));
    }

    @Test
    void deleteIgnoresPathsOutsideUploadFolders() throws Exception {
        Path secret = Files.write(tempDir.resolve("secret.txt"), "secret".getBytes());
        Path own = Files.write(tempDir.resolve("app.txt"), "app".getBytes());

        storage.delete("covers/../../secret.txt");
        storage.delete("/images/covers/article1.jpg");
        storage.delete("https://cdn.test/c.png");
        storage.delete("app.txt");

        assertTrue(Files.exists(secret));
        assertTrue(Files.exists(own));
    }

    @Test
    void deleteWithEmptyPathDoesNothing() {
        assertDoesNotThrow(() -> storage.delete(null));
        assertDoesNotThrow(() -> storage.delete(" "));
        assertDoesNotThrow(() -> storage.delete("content/missing.png"));
    }

    @Test
    void bigContentImageGetsVariantsAndIsLimitedTo1600() throws Exception {
        String relative = storage.save(file("photo.png", png(2000, 1000)), "content");
        Path original = tempDir.resolve(relative);

        assertEquals(1600, ImageIO.read(original.toFile()).getWidth());
        assertEquals(480, ImageIO.read(FileStorageServiceImpl.variantPath(original, 480).toFile()).getWidth());
        assertEquals(960, ImageIO.read(FileStorageServiceImpl.variantPath(original, 960).toFile()).getWidth());
    }

    @Test
    void smallContentImageIsNotEnlarged() throws Exception {
        String relative = storage.save(file("small.png", png(300, 200)), "content");
        Path original = tempDir.resolve(relative);

        assertEquals(300, ImageIO.read(original.toFile()).getWidth());
        assertFalse(Files.exists(FileStorageServiceImpl.variantPath(original, 480)));
        assertFalse(Files.exists(FileStorageServiceImpl.variantPath(original, 960)));
    }

    @Test
    void deleteRemovesContentVariants() throws Exception {
        Path folder = Files.createDirectories(tempDir.resolve("content"));
        Path original = Files.write(folder.resolve("a.png"), new byte[]{1});
        Path small = Files.write(folder.resolve("a-480w.png"), new byte[]{1});

        storage.delete("/uploads/content/a.png");

        assertFalse(Files.exists(original));
        assertFalse(Files.exists(small));
    }

    @Test
    void deleteKeepsFileThatIsStillUsedByAnotherRecord() throws Exception {
        SitePageRepository repository = mock(SitePageRepository.class);
        when(repository.countRowsMentioning("%shared.pdf%")).thenReturn(1L);
        FileStorageServiceImpl service = new FileStorageServiceImpl(mock(MessageSource.class), new LocalObjectStorage(tempDir), repository);
        Path folder = Files.createDirectories(tempDir.resolve("materials"));
        Path pdf = Files.write(folder.resolve("shared.pdf"), "%PDF-1.7".getBytes());

        service.delete("/uploads/materials/shared.pdf");

        assertTrue(Files.exists(pdf));
    }

    @Test
    void deleteRemovesFileWithoutOtherReferences() throws Exception {
        SitePageRepository repository = mock(SitePageRepository.class);
        when(repository.countRowsMentioning("%alone.pdf%")).thenReturn(0L);
        FileStorageServiceImpl service = new FileStorageServiceImpl(mock(MessageSource.class), new LocalObjectStorage(tempDir), repository);
        Path folder = Files.createDirectories(tempDir.resolve("materials"));
        Path pdf = Files.write(folder.resolve("alone.pdf"), "%PDF-1.7".getBytes());

        service.delete("/uploads/materials/alone.pdf");

        assertFalse(Files.exists(pdf));
    }

    @Test
    void missingVariantsAreCreatedForOldImage() throws Exception {
        Path folder = Files.createDirectories(tempDir.resolve("content"));
        Files.write(folder.resolve("old.png"), png(1200, 600));
        Files.write(folder.resolve("old-480w.png"), png(480, 240));

        int created = storage.createMissingVariants("/uploads/content/old.png");

        assertEquals(1, created);
        assertTrue(Files.exists(folder.resolve("old-960w.png")));
        assertEquals(0, storage.createMissingVariants("/uploads/content/old.png"));
    }

    @Test
    void missingVariantsAreNotCreatedForSmallOrMissingImages() throws Exception {
        Path folder = Files.createDirectories(tempDir.resolve("content"));
        Files.write(folder.resolve("small.png"), png(300, 200));

        assertEquals(0, storage.createMissingVariants("/uploads/content/small.png"));
        assertEquals(0, storage.createMissingVariants("/uploads/content/missing.png"));
        assertEquals(0, storage.createMissingVariants("/uploads/materials/doc.pdf"));
        assertFalse(Files.exists(folder.resolve("small-480w.png")));
    }

    private byte[] png(int width, int height) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    @Test
    void unavailableMinioReturns503() throws Exception {
        ObjectStorage objectStorage = mock(ObjectStorage.class);

        when(objectStorage.get("covers/test.png"))
                .thenThrow(new IOException("MinIO unavailable"));

        FileStorageServiceImpl service = new FileStorageServiceImpl(
                mock(MessageSource.class),
                objectStorage
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.load("covers/test.png")
        );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void unavailableMinioWritesErrorToLog(
            CapturedOutput output
    ) throws Exception {

        ObjectStorage objectStorage = mock(ObjectStorage.class);

        when(objectStorage.get("covers/test.png"))
                .thenThrow(new IOException("MinIO unavailable"));

        FileStorageServiceImpl service = new FileStorageServiceImpl(
                mock(MessageSource.class),
                objectStorage
        );

        assertThrows(
                ResponseStatusException.class,
                () -> service.load("covers/test.png")
        );

        assertTrue(output.getOut().contains(
                "Не удалось прочитать файл covers/test.png"
        ));
    }
}

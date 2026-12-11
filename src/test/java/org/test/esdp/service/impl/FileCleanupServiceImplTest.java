package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.repository.SitePageRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FileCleanupServiceImplTest {

    @TempDir
    Path tempDir;

    private SitePageRepository sitePageRepository;
    private FileCleanupServiceImpl cleanup;

    @BeforeEach
    void setUp() {
        sitePageRepository = mock(SitePageRepository.class);
        cleanup = new FileCleanupServiceImpl(sitePageRepository);
        ReflectionTestUtils.setField(cleanup, "uploadDir", tempDir.toString());
    }

    @Test
    void usedNamesAreFoundInTexts() {
        Set<String> names = cleanup.findUsedNames(List.of(
                "(1,<p><img src=\"/uploads/content/a1b2-c3.png\"></p>)",
                "text http://site.kg/uploads/content/xyz.JPG and /uploads/content/xyz.JPG",
                "no images here"
        ));

        assertEquals(Set.of("a1b2-c3.png", "xyz.JPG"), names);
    }

    @Test
    void oldUnusedFileIsOrphanButUsedAndFreshAreNot() {
        Instant now = Instant.now();
        Set<String> used = Set.of("used.png");

        assertTrue(cleanup.isOrphan("old.png", now.minus(Duration.ofHours(25)), used, now));
        assertFalse(cleanup.isOrphan("used.png", now.minus(Duration.ofDays(10)), used, now));
        assertFalse(cleanup.isOrphan("fresh.png", now.minus(Duration.ofHours(2)), used, now));
        assertFalse(cleanup.isOrphan("used-480w.png", now.minus(Duration.ofDays(10)), used, now));
        assertTrue(cleanup.isOrphan("old-960w.png", now.minus(Duration.ofDays(10)), used, now));
    }

    @Test
    void cleanupDeletesOnlyOldOrphans() throws Exception {
        Path folder = Files.createDirectories(tempDir.resolve("content"));
        Path orphan = file(folder, "orphan.png", Duration.ofDays(2));
        Path used = file(folder, "used.png", Duration.ofDays(2));
        Path fresh = file(folder, "fresh.png", Duration.ofHours(1));
        when(sitePageRepository.findTextsWithContentFiles())
                .thenReturn(List.of("<img src=\"/uploads/content/used.png\">"));

        cleanup.cleanContentFolder();

        assertFalse(Files.exists(orphan));
        assertTrue(Files.exists(used));
        assertTrue(Files.exists(fresh));
    }

    @Test
    void missingContentFolderDoesNothing() {
        cleanup.cleanContentFolder();

        assertFalse(Files.exists(tempDir.resolve("content")));
    }

    private Path file(Path folder, String name, Duration age) throws Exception {
        Path file = folder.resolve(name);
        Files.write(file, new byte[]{1, 2, 3});
        Files.setLastModifiedTime(file, FileTime.from(Instant.now().minus(age)));
        return file;
    }
}

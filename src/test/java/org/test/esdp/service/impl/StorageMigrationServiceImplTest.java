package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.test.esdp.service.ObjectStorage;
import org.test.esdp.service.StorageMigrationService.MigrationResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StorageMigrationServiceImplTest {

    @TempDir
    Path uploadDir;

    private FakeRemoteStorage storage;
    private JdbcTemplate jdbcTemplate;
    private StorageMigrationServiceImpl service;

    @BeforeEach
    void setUp() {
        storage = new FakeRemoteStorage();
        jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForList(anyString(), eq(String.class))).thenReturn(List.of());
        service = new StorageMigrationServiceImpl(storage, jdbcTemplate, uploadDir.toString(), true);
        service.setStartRetries(2, 1);
    }

    @Test
    void copiesLocalFilesOnceAndKeepsRelativePathAsKey() throws Exception {
        Files.createDirectories(uploadDir.resolve("covers"));
        Files.createDirectories(uploadDir.resolve("materials"));
        Files.write(uploadDir.resolve("covers/a.png"), new byte[]{1, 2});
        Files.write(uploadDir.resolve("materials/b.pdf"), new byte[]{3});
        Files.write(uploadDir.resolve("test.pdf"), new byte[]{4});

        MigrationResult first = service.migrateLocalFiles();
        MigrationResult second = service.migrateLocalFiles();

        assertEquals(3, first.copied());
        assertEquals(0, second.copied());
        assertEquals(3, second.skipped());
        assertArrayEquals(new byte[]{1, 2}, storage.objects.get("covers/a.png"));
        assertEquals("image/png", storage.types.get("covers/a.png"));
        assertEquals("application/pdf", storage.types.get("materials/b.pdf"));
        assertTrue(storage.objects.containsKey("test.pdf"));
        assertTrue(Files.exists(uploadDir.resolve("covers/a.png")));
    }

    @Test
    void doesNothingWhenFilesStayOnLocalDisk() {
        StorageMigrationServiceImpl local = new StorageMigrationServiceImpl(
                new LocalObjectStorage(uploadDir), jdbcTemplate, uploadDir.toString(), true);

        assertEquals(new MigrationResult(0, 0, 0), local.migrateLocalFiles());
    }

    @Test
    void reportsDatabaseLinksThatAreMissingInStorage() {
        storage.objects.put("covers/11111111-1111-1111-1111-111111111111.png", new byte[]{1});
        when(jdbcTemplate.queryForList(startsWith("SELECT cover_url FROM courses"), eq(String.class)))
                .thenReturn(List.of("/uploads/covers/11111111-1111-1111-1111-111111111111.png"));
        when(jdbcTemplate.queryForList(startsWith("SELECT file_url FROM products"), eq(String.class)))
                .thenReturn(List.of("products/22222222-2222-2222-2222-222222222222.pdf"));
        when(jdbcTemplate.queryForList(startsWith("SELECT content FROM module_items"), eq(String.class)))
                .thenReturn(List.of("<p><img src=\"/uploads/content/33333333-3333-3333-3333-333333333333.jpg\"></p>"));
        when(jdbcTemplate.queryForList(startsWith("SELECT attachment_url FROM module_items"), eq(String.class)))
                .thenReturn(List.of("../../etc/passwd"));

        List<String> missing = service.findMissingFiles();

        assertEquals(List.of(
                "products/22222222-2222-2222-2222-222222222222.pdf",
                "../../etc/passwd",
                "content/33333333-3333-3333-3333-333333333333.jpg"
        ), missing);
    }

    @Test
    void onStartupPreparesStorageMigratesAndChecksLinks() throws Exception {
        Files.write(uploadDir.resolve("test.pdf"), new byte[]{4});

        service.onReady();

        assertTrue(storage.prepared);
        assertTrue(storage.objects.containsKey("test.pdf"));
        verify(jdbcTemplate).queryForList(startsWith("SELECT cover_url FROM courses"), eq(String.class));
    }

    @Test
    void onStartupSkipsMigrationWhenStorageIsDown() throws Exception {
        storage.down = true;
        Files.write(uploadDir.resolve("test.pdf"), new byte[]{4});

        service.onReady();

        assertFalse(storage.objects.containsKey("test.pdf"));
        verify(jdbcTemplate, never()).queryForList(anyString(), eq(String.class));
    }

    @Test
    void onStartupDoesNotMigrateWhenTurnedOff() throws Exception {
        Files.write(uploadDir.resolve("test.pdf"), new byte[]{4});
        StorageMigrationServiceImpl off = new StorageMigrationServiceImpl(
                storage, jdbcTemplate, uploadDir.toString(), false);

        off.onReady();

        assertTrue(storage.prepared);
        assertFalse(storage.objects.containsKey("test.pdf"));
    }

    static class FakeRemoteStorage implements ObjectStorage {

        final Map<String, byte[]> objects = new HashMap<>();
        final Map<String, String> types = new HashMap<>();
        boolean prepared;
        boolean down;

        @Override
        public void prepare() throws IOException {
            if (down) {
                throw new IOException("down");
            }
            prepared = true;
        }

        @Override
        public void put(String key, InputStream data, long size, String contentType) throws IOException {
            objects.put(key, data.readAllBytes());
            types.put(key, contentType);
        }

        @Override
        public Optional<Resource> get(String key) {
            byte[] bytes = objects.get(key);
            if (bytes == null) {
                return Optional.empty();
            }
            return Optional.of(new ByteArrayResource(bytes));
        }

        @Override
        public boolean exists(String key) {
            return objects.containsKey(key);
        }

        @Override
        public void delete(String key) {
            objects.remove(key);
            types.remove(key);
        }

        @Override
        public boolean isRemote() {
            return true;
        }

        @Override
        public String describe() {
            return "fake";
        }
    }
}

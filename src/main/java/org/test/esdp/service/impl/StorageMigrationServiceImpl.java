package org.test.esdp.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.test.esdp.service.ObjectStorage;
import org.test.esdp.service.StorageMigrationService;
import org.test.esdp.util.StorageKeys;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
@Slf4j
public class StorageMigrationServiceImpl implements StorageMigrationService {

    private static final Pattern CONTENT_IMAGE =
            Pattern.compile("/uploads/(content/[0-9a-fA-F-]{36}\\.(?i:jpg|jpeg|png|webp))");

    private static final String[] FILE_QUERIES = {
            "SELECT cover_url FROM courses WHERE cover_url LIKE '/uploads/%'",
            "SELECT cover_url FROM articles WHERE cover_url LIKE '/uploads/%'",
            "SELECT cover_url FROM products WHERE cover_url LIKE '/uploads/%'",
            "SELECT file_url FROM products WHERE file_url IS NOT NULL AND file_url <> ''",
            "SELECT attachment_url FROM module_items WHERE attachment_url IS NOT NULL AND attachment_url <> ''",
            "SELECT attachment_url FROM module_item_translations WHERE attachment_url IS NOT NULL AND attachment_url <> ''"
    };

    private static final String[] CONTENT_QUERIES = {
            "SELECT content FROM module_items WHERE content LIKE '%/uploads/content/%'",
            "SELECT content FROM module_item_translations WHERE content LIKE '%/uploads/content/%'",
            "SELECT content FROM articles WHERE content LIKE '%/uploads/content/%'"
    };

    private final ObjectStorage storage;
    private final JdbcTemplate jdbcTemplate;
    private final Path uploadDir;
    private final boolean migrateOnStart;
    private int startAttempts = 10;
    private long startRetryDelayMillis = 3000;

    public StorageMigrationServiceImpl(
            ObjectStorage storage,
            JdbcTemplate jdbcTemplate,
            @Value("${app.upload-dir}") String uploadDir,
            @Value("${app.storage.migrate-local:true}") boolean migrateOnStart
    ) {
        this.storage = storage;
        this.jdbcTemplate = jdbcTemplate;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        this.migrateOnStart = migrateOnStart;
    }

    void setStartRetries(int attempts, long delayMillis) {
        this.startAttempts = attempts;
        this.startRetryDelayMillis = delayMillis;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        if (!storage.isRemote()) {
            prepareStorage();
            return;
        }
        if (!prepareWithRetries() || !migrateOnStart) {
            return;
        }

        MigrationResult result = migrateLocalFiles();
        if (result.copied() > 0 || result.failed() > 0) {
            log.info("Перенос файлов в MinIO: скопировано {}, уже были {}, ошибок {}",
                    result.copied(), result.skipped(), result.failed());
        }

        List<String> missing = findMissingFiles();
        if (missing.isEmpty()) {
            log.info("Проверка ссылок на файлы: битых ссылок нет");
        } else {
            log.warn("Проверка ссылок на файлы: в хранилище нет {} файлов: {}", missing.size(), missing);
        }
    }

    @Override
    public boolean prepareStorage() {
        try {
            storage.prepare();
            log.info("Хранилище файлов: {}", storage.describe());
            return true;
        } catch (IOException e) {
            log.warn("Хранилище файлов пока недоступно ({}): {}", storage.describe(), e.getMessage());
            return false;
        }
    }

    private boolean prepareWithRetries() {
        for (int attempt = 1; attempt <= startAttempts; attempt++) {
            if (prepareStorage()) {
                return true;
            }
            if (attempt < startAttempts) {
                try {
                    Thread.sleep(startRetryDelayMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        log.error("Хранилище файлов недоступно, загрузка и скачивание файлов работать не будут: {}",
                storage.describe());
        return false;
    }

    @Override
    public MigrationResult migrateLocalFiles() {
        int copied = 0;
        int skipped = 0;
        int failed = 0;

        if (!storage.isRemote() || !Files.isDirectory(uploadDir)) {
            return new MigrationResult(0, 0, 0);
        }

        try (Stream<Path> files = Files.walk(uploadDir)) {
            Iterator<Path> iterator = files.iterator();
            while (iterator.hasNext()) {
                Path file = iterator.next();
                if (!Files.isRegularFile(file)) {
                    continue;
                }

                String key = StorageKeys.normalize(uploadDir.relativize(file).toString().replace('\\', '/'));
                if (key == null) {
                    continue;
                }

                try {
                    if (storage.exists(key)) {
                        skipped++;
                        continue;
                    }
                    try (InputStream stream = Files.newInputStream(file)) {
                        storage.put(key, stream, Files.size(file), StorageKeys.contentType(key));
                    }
                    copied++;
                } catch (IOException e) {
                    failed++;
                    log.warn("Не удалось перенести файл {} в MinIO: {}", key, e.getMessage());
                }
            }
        } catch (IOException e) {
            log.error("Не удалось прочитать папку {}: {}", uploadDir, e.getMessage());
        }

        return new MigrationResult(copied, skipped, failed);
    }

    @Override
    public List<String> findMissingFiles() {
        Set<String> keys = new LinkedHashSet<>();

        for (String sql : FILE_QUERIES) {
            for (String value : jdbcTemplate.queryForList(sql, String.class)) {
                String key = StorageKeys.normalize(value);
                keys.add(key == null ? value : key);
            }
        }

        for (String sql : CONTENT_QUERIES) {
            for (String content : jdbcTemplate.queryForList(sql, String.class)) {
                Matcher matcher = CONTENT_IMAGE.matcher(content);
                while (matcher.find()) {
                    keys.add(matcher.group(1));
                }
            }
        }

        List<String> missing = new ArrayList<>();
        for (String key : keys) {
            try {
                if (StorageKeys.normalize(key) == null || !storage.exists(key)) {
                    missing.add(key);
                }
            } catch (IOException e) {
                missing.add(key);
            }
        }
        return missing;
    }
}

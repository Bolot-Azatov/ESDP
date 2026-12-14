package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.FileCleanupService;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileCleanupServiceImpl implements FileCleanupService {

    private static final Pattern CONTENT_FILE =
            Pattern.compile("uploads/content/([A-Za-z0-9-]+\\.(?i:jpg|jpeg|png|webp))");

    private static final Duration MIN_AGE = Duration.ofHours(24);

    private final SitePageRepository sitePageRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Value("${app.storage.minio.endpoint:}")
    private String minioEndpoint;

    @Override
    @Scheduled(cron = "0 30 3 * * *")
    public void cleanContentFolder() {
        // Этот проход работает только с локальными файлами, не с объектами MinIO.
        if (minioEndpoint != null && !minioEndpoint.isBlank()) {
            log.debug("Локальная очистка отключена: файлы хранятся в MinIO");
            return;
        }
        Path folder = Path.of(uploadDir).toAbsolutePath().normalize().resolve("content");
        if (!Files.isDirectory(folder)) {
            return;
        }

        Set<String> used = findUsedNames(sitePageRepository.findTextsWithContentFiles());
        Instant now = Instant.now();
        int removed = 0;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(folder)) {
            for (Path file : files) {
                if (!Files.isRegularFile(file)) {
                    continue;
                }
                Instant modified = Files.getLastModifiedTime(file).toInstant();
                if (isOrphan(file.getFileName().toString(), modified, used, now)) {
                    Files.deleteIfExists(file);
                    removed++;
                }
            }
        } catch (IOException ex) {
            log.warn("Не удалось очистить папку uploads/content");
        }

        log.info("Очистка uploads/content: удалено файлов {}", removed);
    }

    public Set<String> findUsedNames(List<String> texts) {
        Set<String> names = new HashSet<>();
        if (texts == null) {
            return names;
        }
        for (String text : texts) {
            if (text == null) {
                continue;
            }
            Matcher matcher = CONTENT_FILE.matcher(text);
            while (matcher.find()) {
                names.add(matcher.group(1));
            }
        }
        return names;
    }

    public boolean isOrphan(String name, Instant modified, Set<String> used, Instant now) {
        String original = name.replaceAll("-(480|960)w(?=\\.)", "");
        return !used.contains(original) && modified.isBefore(now.minus(MIN_AGE));
    }
}

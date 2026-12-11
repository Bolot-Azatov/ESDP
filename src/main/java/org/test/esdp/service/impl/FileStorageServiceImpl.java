package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.service.FileStorageService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private static final long MAX_BYTES = 20L * 1024 * 1024;

    private static final long MAX_CONTENT_IMAGE_BYTES = 5L * 1024 * 1024;

    private static final int MAX_IMAGE_WIDTH = 1600;

    private static final int[] VARIANT_WIDTHS = {480, 960};

    private static final Set<String> IMAGE_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp");

    private final MessageSource messageSource;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    public String save(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw error("admin.upload.empty", HttpStatus.BAD_REQUEST);
        }

        if (!"covers".equals(folder) && !"materials".equals(folder)
                && !"content".equals(folder) && !"products".equals(folder)) {
            throw error("admin.upload.invalidFolder", HttpStatus.BAD_REQUEST);
        }

        if (file.getSize() > MAX_BYTES) {
            throw error("admin.upload.tooLarge", HttpStatus.PAYLOAD_TOO_LARGE);
        }

        if ("content".equals(folder) && file.getSize() > MAX_CONTENT_IMAGE_BYTES) {
            throw error("admin.upload.imageTooLarge", HttpStatus.PAYLOAD_TOO_LARGE);
        }

        String original = file.getOriginalFilename();

        if ("content".equals(folder) && (original == null ||
                !original.matches("(?s)^[^\\/]*\\.(?i:jpg|jpeg|png|webp)$"))) {
            throw error("admin.upload.imageOnly", HttpStatus.BAD_REQUEST);
        }

        if (original == null ||
                !original.matches("(?s)^[^\\/]*\\.(?i:pdf|jpg|jpeg|png|webp)$")) {
            throw error("admin.upload.invalidType", HttpStatus.BAD_REQUEST);
        }

        String extension = original
                .substring(original.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        if ((("covers".equals(folder) || "content".equals(folder)) &&
                !IMAGE_EXTENSIONS.contains(extension))
                || (("materials".equals(folder) || "products".equals(folder)) &&
                !"pdf".equals(extension))) {
            throw error("admin.upload.invalidType", HttpStatus.BAD_REQUEST);
        }

        try (InputStream stream = file.getInputStream()) {
            byte[] signature = stream.readNBytes(12);

            if (!matchesSignature(extension, signature)) {
                throw error("admin.upload.invalidType", HttpStatus.BAD_REQUEST);
            }
        } catch (IOException ex) {
            throw error("admin.upload.failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        Path base = Path.of(uploadDir).toAbsolutePath().normalize();
        Path targetDir = base.resolve(folder).normalize();

        try {
            Files.createDirectories(targetDir);

            if (!targetDir.toRealPath().startsWith(base.toRealPath())) {
                throw error("admin.upload.invalidFolder", HttpStatus.BAD_REQUEST);
            }

            Path target = targetDir.resolve(
                    UUID.randomUUID() + "." + extension
            ).normalize();

            if (!target.startsWith(targetDir) ||
                    Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                throw error("admin.upload.failed", HttpStatus.INTERNAL_SERVER_ERROR);
            }

            try (InputStream stream = file.getInputStream()) {
                Files.copy(stream, target);
            }

            if ("content".equals(folder) && !"webp".equals(extension)) {
                createVariants(target);
            }

            return folder + "/" + target.getFileName();

        } catch (IOException ex) {
            throw error("admin.upload.failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public void delete(String path) {
        if (path == null || path.isBlank()) {
            return;
        }

        String relative = path.startsWith("/uploads/") ? path.substring("/uploads/".length()) : path;

        if (!relative.startsWith("covers/") && !relative.startsWith("materials/")
                && !relative.startsWith("content/") && !relative.startsWith("products/")) {
            return;
        }

        Path base = Path.of(uploadDir).toAbsolutePath().normalize();
        Path target = base.resolve(relative).normalize();

        if (!target.startsWith(base)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
            if (relative.startsWith("content/")) {
                for (int width : VARIANT_WIDTHS) {
                    Files.deleteIfExists(variantPath(target, width));
                }
            }
        } catch (IOException ex) {
            log.warn("Не удалось удалить файл {}", relative);
        }
    }

    public static Path variantPath(Path original, int width) {
        String name = original.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return original.resolveSibling(name.substring(0, dot) + "-" + width + "w" + name.substring(dot));
    }

    private void createVariants(Path original) {
        try {
            BufferedImage image = ImageIO.read(original.toFile());
            if (image == null) {
                return;
            }

            int width = image.getWidth();

            if (width > MAX_IMAGE_WIDTH) {
                Path temp = original.resolveSibling("tmp-" + original.getFileName());
                Thumbnails.of(original.toFile()).width(MAX_IMAGE_WIDTH).toFile(temp.toFile());
                Files.move(temp, original, StandardCopyOption.REPLACE_EXISTING);
            }

            for (int variantWidth : VARIANT_WIDTHS) {
                if (width > variantWidth) {
                    Thumbnails.of(original.toFile())
                            .width(variantWidth)
                            .toFile(variantPath(original, variantWidth).toFile());
                }
            }
        } catch (IOException | RuntimeException ex) {
            log.warn("Не удалось создать уменьшенные копии {}", original.getFileName());
        }
    }

    private static boolean matchesSignature(String extension, byte[] data) {
        if (extension.equals("pdf")) {
            return starts(data, new byte[]{'%', 'P', 'D', 'F', '-'});
        }

        if (extension.equals("png")) {
            return starts(data, new byte[]{
                    (byte) 137, 'P', 'N', 'G', 13, 10, 26, 10
            });
        }

        if (extension.equals("jpg") || extension.equals("jpeg")) {
            return starts(data, new byte[]{
                    (byte) 255, (byte) 216, (byte) 255
            });
        }

        return data.length >= 12 &&
                starts(data, new byte[]{'R', 'I', 'F', 'F'}) &&
                data[8] == 'W' &&
                data[9] == 'E' &&
                data[10] == 'B' &&
                data[11] == 'P';
    }

    private static boolean starts(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) {
            return false;
        }

        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }

        return true;
    }

    private ResponseStatusException error(String key, HttpStatus status) {
        return new ResponseStatusException(
                status,
                messageSource.getMessage(
                        key,
                        null,
                        LocaleContextHolder.getLocale()
                )
        );
    }
}

package org.test.esdp.service.impl;

import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.ObjectStorage;
import org.test.esdp.util.StorageKeys;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final long MAX_CONTENT_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_IMAGE_WIDTH = 1600;
    private static final int[] VARIANT_WIDTHS = {480, 960};
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> FOLDERS = Set.of("covers", "materials", "content", "products");

    private final MessageSource messageSource;
    private final ObjectStorage objectStorage;
    private final SitePageRepository sitePageRepository;

    public FileStorageServiceImpl(MessageSource messageSource, ObjectStorage objectStorage) {
        this(messageSource, objectStorage, null);
    }

    @Autowired
    public FileStorageServiceImpl(MessageSource messageSource, ObjectStorage objectStorage,
                                  SitePageRepository sitePageRepository) {
        this.messageSource = messageSource;
        this.objectStorage = objectStorage;
        this.sitePageRepository = sitePageRepository;
    }

    @Override
    public String save(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw error("admin.upload.empty", HttpStatus.BAD_REQUEST);
        }
        if (!FOLDERS.contains(folder)) {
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
                !original.matches("(?s)^[^\\\\/]*\\.(?i:jpg|jpeg|png|webp)$"))) {
            throw error("admin.upload.imageOnly", HttpStatus.BAD_REQUEST);
        }
        if (original == null ||
                !original.matches("(?s)^[^\\\\/]*\\.(?i:pdf|jpg|jpeg|png|webp)$")) {
            throw error("admin.upload.invalidType", HttpStatus.BAD_REQUEST);
        }

        String extension = original.substring(original.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);
        if ((("covers".equals(folder) || "content".equals(folder)) &&
                !IMAGE_EXTENSIONS.contains(extension)) ||
                (("materials".equals(folder) || "products".equals(folder)) &&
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

        String key = folder + "/" + UUID.randomUUID() + "." + extension;
        try {
            if ("content".equals(folder) && !"webp".equals(extension)) {
                saveContentImage(file, key, extension);
            } else {
                try (InputStream stream = file.getInputStream()) {
                    objectStorage.put(key, stream, file.getSize(), StorageKeys.contentType(key));
                }
            }
        } catch (IOException ex) {
            log.error("Не удалось сохранить файл {}: {}", key, ex.getMessage());
            throw error("admin.upload.failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return key;
    }

    private void saveContentImage(MultipartFile file, String key, String extension) throws IOException {
        byte[] original = file.getBytes();
        BufferedImage image;
        try (ByteArrayInputStream stream = new ByteArrayInputStream(original)) {
            image = ImageIO.read(stream);
        } catch (IOException | RuntimeException ex) {
            log.warn("Не удалось обработать изображение {}", key);
            image = null;
        }

        if (image == null) {
            // Подпись файла уже проверена; оставляем байты без оптимизации.
            putBytes(key, original);
            return;
        }

        byte[] mainImage = original;
        if (image.getWidth() > MAX_IMAGE_WIDTH) {
            mainImage = resized(image, MAX_IMAGE_WIDTH, extension);
        }
        putBytes(key, mainImage);

        for (int width : VARIANT_WIDTHS) {
            if (image.getWidth() > width) {
                String variant = variantKey(key, width);
                try {
                    putBytes(variant, resized(image, width, extension));
                } catch (IOException | RuntimeException ex) {
                    // Оригинал уже сохранён; отсутствие варианта не должно ломать загрузку.
                    log.warn("Не удалось создать вариант {}: {}", variant, ex.getMessage());
                }
            }
        }
    }

    private byte[] resized(BufferedImage image, int width, String extension) throws IOException {
        String format = "jpeg".equals(extension) ? "jpg" : extension;
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            Thumbnails.of(image).width(width).outputFormat(format).toOutputStream(bytes);
            return bytes.toByteArray();
        }
    }

    private void putBytes(String key, byte[] bytes) throws IOException {
        try (ByteArrayInputStream stream = new ByteArrayInputStream(bytes)) {
            objectStorage.put(key, stream, bytes.length, StorageKeys.contentType(key));
        }
    }

    @Override
    public Optional<Resource> load(String path) {
        String key = StorageKeys.normalize(path);
        if (key == null) {
            return Optional.empty();
        }
        try {
            return objectStorage.get(key);
        } catch (IOException ex) {
            log.error("Не удалось прочитать файл {}: {}", key, ex.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public void delete(String path) {
        String key = StorageKeys.normalize(path);
        if (key == null || FOLDERS.stream().noneMatch(folder -> key.startsWith(folder + "/"))) {
            return;
        }
        if (isUsed(key)) {
            log.info("Файл {} не удалён: на него ещё ссылаются другие записи", key);
            return;
        }
        try {
            objectStorage.delete(key);
            if (key.startsWith("content/")) {
                for (int width : VARIANT_WIDTHS) {
                    objectStorage.delete(variantKey(key, width));
                }
            }
        } catch (IOException ex) {
            log.warn("Не удалось удалить файл {}: {}", key, ex.getMessage());
        }
    }

    @Override
    public int createMissingVariants(String path) {
        String key = StorageKeys.normalize(path);
        if (key == null || !key.startsWith("content/") || key.toLowerCase(Locale.ROOT).endsWith(".webp")) {
            return 0;
        }
        String extension = key.substring(key.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        try {
            Optional<Resource> resource = objectStorage.get(key);
            if (resource.isEmpty()) {
                return 0;
            }
            BufferedImage image;
            try (InputStream stream = resource.get().getInputStream()) {
                image = ImageIO.read(stream);
            }
            if (image == null) {
                return 0;
            }
            int created = 0;
            for (int width : VARIANT_WIDTHS) {
                String variant = variantKey(key, width);
                if (image.getWidth() > width && !objectStorage.exists(variant)) {
                    putBytes(variant, resized(image, width, extension));
                    created++;
                }
            }
            return created;
        } catch (IOException | RuntimeException ex) {
            log.warn("Не удалось создать копии для {}: {}", key, ex.getMessage());
            return 0;
        }
    }

    private boolean isUsed(String key) {
        if (sitePageRepository == null) {
            return false;
        }
        String name = key.substring(key.lastIndexOf('/') + 1);
        Long count = sitePageRepository.countRowsMentioning("%" + name + "%");
        return count != null && count > 0;
    }

    private static String variantKey(String original, int width) {
        int dot = original.lastIndexOf('.');
        return original.substring(0, dot) + "-" + width + "w" + original.substring(dot);
    }

    public static Path variantPath(Path original, int width) {
        String name = original.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return original.resolveSibling(name.substring(0, dot) + "-" + width + "w" + name.substring(dot));
    }

    private static boolean matchesSignature(String extension, byte[] data) {
        if (extension.equals("pdf")) {
            return starts(data, new byte[]{'%', 'P', 'D', 'F', '-'});
        }
        if (extension.equals("png")) {
            return starts(data, new byte[]{(byte) 137, 'P', 'N', 'G', 13, 10, 26, 10});
        }
        if (extension.equals("jpg") || extension.equals("jpeg")) {
            return starts(data, new byte[]{(byte) 255, (byte) 216, (byte) 255});
        }
        return data.length >= 12 &&
                starts(data, new byte[]{'R', 'I', 'F', 'F'}) &&
                data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P';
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
        return new ResponseStatusException(status,
                messageSource.getMessage(key, null, LocaleContextHolder.getLocale()));
    }
}

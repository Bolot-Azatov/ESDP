
package org.test.esdp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

@Controller
public class UploadedCoverController {

    private static final Set<String> TYPES =
            Set.of("jpg", "jpeg", "png", "webp");

    @Value("${app.upload-dir}")
    private String uploadDir;

    @GetMapping("/uploads/covers/{name:.+}")
    public ResponseEntity<Resource> cover(@PathVariable String name) {
        return serve("covers", name);
    }

    @GetMapping("/uploads/content/{name:.+}")
    public ResponseEntity<Resource> contentImage(@PathVariable String name) {
        return serve("content", name);
    }

    private ResponseEntity<Resource> serve(String folder, String name) {
        if (!name.matches("[0-9a-fA-F-]{36}(-480w|-960w)?\\.(?i:jpg|jpeg|png|webp)")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        String extension = name
                .substring(name.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);

        if (!TYPES.contains(extension)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Path base = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize()
                .resolve(folder);

        Path file = base.resolve(name).normalize();

        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        MediaType type = switch (extension) {
            case "png" -> MediaType.IMAGE_PNG;
            case "webp" -> MediaType.parseMediaType("image/webp");
            default -> MediaType.IMAGE_JPEG;
        };

        return ResponseEntity.ok()
                .header("X-Content-Type-Options", "nosniff")
                .contentType(type)
                .body(new FileSystemResource(file));
    }
}

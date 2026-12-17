package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.util.StorageKeys;

import java.time.Duration;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class UploadedCoverController {

    private static final CacheControl IMAGE_CACHE =
            CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable();

    private final FileStorageService fileStorageService;

    @GetMapping("/uploads/covers/{name:.+}")
    public ResponseEntity<Resource> cover(@PathVariable String name) {
        return serve("covers", name);
    }

    @GetMapping("/uploads/content/{name:.+}")
    public ResponseEntity<Resource> contentImage(@PathVariable String name) {
        return serve("content", name);
    }

    private ResponseEntity<Resource> serve(String folder, String name) {
        if (!name.matches(
                "[0-9a-fA-F-]{36}(-480w|-960w)?\\.(?i:jpg|jpeg|png|webp)"
        )) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        String key = folder + "/" + name;

        Optional<Resource> resource = fileStorageService.load(key);

        if (resource.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok()
                .cacheControl(IMAGE_CACHE)
                .header("X-Content-Type-Options", "nosniff")
                .header("Cache-Control", "public, max-age=2592000")
                .contentType(MediaType.parseMediaType(StorageKeys.contentType(key)))
                .body(resource.get());
    }
}

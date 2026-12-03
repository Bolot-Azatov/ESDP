package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.service.FileStorageService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AdminContentImageController {

    private final FileStorageService fileStorageService;

    @PostMapping("/admin/content-images")
    public ResponseEntity<Map<String, String>> upload(@RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            String path = fileStorageService.save(file, "content");
            return ResponseEntity.ok(Map.of("location", "/uploads/" + path));
        } catch (ResponseStatusException e) {
            String reason = e.getReason() != null ? e.getReason() : "";
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("error", reason));
        }
    }
}

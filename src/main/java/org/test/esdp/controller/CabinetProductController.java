package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.ProductService;
import org.test.esdp.service.UserService;
import org.test.esdp.util.StorageKeys;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class CabinetProductController {

    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    @GetMapping("/cabinet/products/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        if (!orderService.hasPaidProduct(user, id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Продукт не куплен");
        }

        Product product = productService.getById(id);
        String key = StorageKeys.normalize(product.getFileUrl());
        if (key == null || !key.startsWith("products/")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        Optional<Resource> file = fileStorageService.load(key);
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        String name = product.getTitle().trim().replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_") + ".pdf";
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(name, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.APPLICATION_PDF)
                .body(file.get());
    }
}

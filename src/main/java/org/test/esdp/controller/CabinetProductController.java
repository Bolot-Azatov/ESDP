package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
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
import org.test.esdp.service.OrderService;
import org.test.esdp.service.ProductService;
import org.test.esdp.service.UserService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Controller
@RequiredArgsConstructor
public class CabinetProductController {

    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @GetMapping("/cabinet/products/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        if (!orderService.hasPaidProduct(user, id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Продукт не куплен");
        }

        Product product = productService.getById(id);
        String fileUrl = product.getFileUrl();
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        Path base = Path.of(uploadDir).toAbsolutePath().normalize().resolve("products");
        Path file = base.getParent().resolve(fileUrl).normalize();
        if (!file.startsWith(base) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        String name = product.getTitle().trim().replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_") + ".pdf";
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(name, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new FileSystemResource(file));
    }
}

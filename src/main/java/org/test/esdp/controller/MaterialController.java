package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.UserService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
@Slf4j
public class MaterialController {

    private final ModuleItemRepository moduleItemRepository;
    private final UserService userService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ContentTranslationService contentTranslationService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @GetMapping("/materials/{itemId}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Long itemId,
                                                     Authentication authentication,
                                                     Locale locale) {
        User user = userService.getByEmail(authentication.getName());

        ModuleItem item = moduleItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Элемент не найден"));

        Long courseId = item.getModule().getCourse().getId();
        accessService.checkAccess(user, courseId);

        String attachmentUrl = contentTranslationService
                .getTexts(courseService.getStructure(courseId), ContentLanguage.from(locale))
                .item(item)
                .getAttachmentUrl();

        if (attachmentUrl == null || attachmentUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал отсутствует");
        }

        Path base = Path.of(uploadDir).toAbsolutePath().normalize();
        Path file = base.resolve(attachmentUrl).normalize();

        if (!file.startsWith(base) || !Files.exists(file)) {
            log.warn("Попытка доступа к несуществующему файлу или Path Traversal: {}", file);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        Resource resource = new FileSystemResource(file);
        String fileName = file.getFileName().toString();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

}
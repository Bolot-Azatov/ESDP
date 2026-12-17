package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.test.esdp.dto.ItemText;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.UserService;
import org.test.esdp.util.StorageKeys;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class MaterialController {

    private final UserService userService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ContentTranslationService contentTranslationService;
    private final FileStorageService fileStorageService;

    @GetMapping("/materials/{itemId}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Long itemId,
                                                     Authentication authentication,
                                                     Locale locale) {
        User user = userService.getByEmail(authentication.getName());

        Long courseId = courseService.getItem(itemId).getModule().getCourse().getId();
        accessService.checkAccess(user, courseId);
        ModuleItem item = courseService.getVisibleItem(courseId, itemId);

        ItemText itemText = contentTranslationService
                .getTexts(courseService.getStructure(courseId), ContentLanguage.from(locale))
                .item(item);
        String attachmentUrl = itemText.getAttachmentUrl();

        if (attachmentUrl == null || attachmentUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Материал отсутствует");
        }

        String key = StorageKeys.normalize(attachmentUrl);
        Optional<Resource> resource = fileStorageService.load(attachmentUrl);

        if (key == null || resource.isEmpty()) {
            log.warn("Материал {} не найден в хранилище", itemId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл не найден");
        }

        String fileName = buildDownloadName(itemText.getTitle(), key);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(StorageKeys.contentType(key)))
                .body(resource.get());
    }

    private String buildDownloadName(String title, String key) {
        String storedName = StorageKeys.fileName(key);
        String extension = StorageKeys.extension(key);
        if (!extension.isEmpty()) {
            extension = "." + extension;
        }

        if (title == null || title.isBlank()) {
            return storedName;
        }

        String name = title.trim().replaceAll("[\\\\/:*?<>|\\r\\n]", "_");
        return name + extension;
    }
}

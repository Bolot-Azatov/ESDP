package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.ImageVariantResult;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.ImageVariantService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageVariantServiceImpl implements ImageVariantService {

    private static final Pattern CONTENT_FILE =
            Pattern.compile("uploads/content/([0-9a-fA-F-]{36}\\.(?i:jpg|jpeg|png))");

    private final SitePageRepository sitePageRepository;
    private final FileStorageService fileStorageService;

    @Override
    public ImageVariantResult createMissingVariants() {
        Set<String> names = new HashSet<>();
        List<String> texts = sitePageRepository.findTextsWithContentFiles();
        for (String text : texts) {
            if (text == null) {
                continue;
            }
            Matcher matcher = CONTENT_FILE.matcher(text);
            while (matcher.find()) {
                names.add(matcher.group(1));
            }
        }

        int created = 0;
        for (String name : names) {
            created += fileStorageService.createMissingVariants("content/" + name);
        }
        log.info("Уменьшенные копии: проверено картинок {}, создано копий {}", names.size(), created);
        return new ImageVariantResult(names.size(), created);
    }
}

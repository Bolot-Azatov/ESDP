package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.test.esdp.dto.ImageVariantResult;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.FileStorageService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ImageVariantServiceImplTest {

    private static final String FIRST = "123e4567-e89b-12d3-a456-426614174000.png";
    private static final String SECOND = "223e4567-e89b-12d3-a456-426614174000.jpg";

    @Test
    void createsVariantsForEveryImageFoundInTexts() {
        SitePageRepository repository = mock(SitePageRepository.class);
        FileStorageService storage = mock(FileStorageService.class);
        when(repository.findTextsWithContentFiles()).thenReturn(List.of(
                "<img src=\"/uploads/content/" + FIRST + "\"><img src=\"/uploads/content/" + FIRST + "\">",
                "<img src=\"/uploads/content/" + SECOND + "\">"
        ));
        when(storage.createMissingVariants("content/" + FIRST)).thenReturn(2);
        when(storage.createMissingVariants("content/" + SECOND)).thenReturn(0);

        ImageVariantResult result = new ImageVariantServiceImpl(repository, storage).createMissingVariants();

        assertEquals(2, result.getChecked());
        assertEquals(2, result.getCreated());
    }

    @Test
    void webpAndForeignLinksAreSkipped() {
        SitePageRepository repository = mock(SitePageRepository.class);
        FileStorageService storage = mock(FileStorageService.class);
        when(repository.findTextsWithContentFiles()).thenReturn(List.of(
                "<img src=\"/uploads/content/323e4567-e89b-12d3-a456-426614174000.webp\">",
                "<img src=\"https://evil.example/uploads/content/x.png\">"
        ));

        ImageVariantResult result = new ImageVariantServiceImpl(repository, storage).createMissingVariants();

        assertEquals(0, result.getChecked());
        verify(storage, never()).createMissingVariants(anyString());
    }
}

package org.test.esdp.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.test.esdp.model.SitePage;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class FileReferenceCountIntegrationTest {

    @Autowired
    private SitePageRepository sitePageRepository;

    @Test
    void fileUsedByTwoRecordsIsCountedTwice() {
        String name = UUID.randomUUID() + ".pdf";
        SitePage first = sitePageRepository.save(page("/uploads/materials/" + name));
        SitePage second = sitePageRepository.save(page("/uploads/materials/" + name));
        try {
            assertEquals(2L, sitePageRepository.countRowsMentioning("%" + name + "%"));
            assertEquals(0L, sitePageRepository.countRowsMentioning("%" + UUID.randomUUID() + ".pdf%"));
        } finally {
            sitePageRepository.delete(first);
            sitePageRepository.delete(second);
        }
    }

    private SitePage page(String imageUrl) {
        return SitePage.builder()
                .slug("test-" + UUID.randomUUID().toString().substring(0, 8))
                .lang("ru")
                .title("Test")
                .imageUrl(imageUrl)
                .build();
    }
}

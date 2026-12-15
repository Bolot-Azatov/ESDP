package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.SitePageForm;
import org.test.esdp.dto.SitePageView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.SitePage;
import org.test.esdp.repository.SitePageRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SitePageServiceImplTest {

    @Mock
    private SitePageRepository sitePageRepository;

    private SitePageServiceImpl service() {
        return new SitePageServiceImpl(sitePageRepository, new MarkdownServiceImpl());
    }

    @Test
    void pageIsLoadedBySlugInRequestedLanguage() {
        when(sitePageRepository.findBySlugAndLang("legal-offer", "ru")).thenReturn(Optional.empty());
        when(sitePageRepository.findBySlugAndLang("legal-offer", "ky"))
                .thenReturn(Optional.of(page("legal-offer", "ky", "Ачык оферта", "<p>Текст</p>")));

        SitePageView view = service().getPage("legal-offer", ContentLanguage.KY);

        assertEquals("Ачык оферта", view.getTitle());
        assertEquals("<p>Текст</p>", view.getHtml());
    }

    @Test
    void missingTranslationFallsBackToRussian() {
        when(sitePageRepository.findBySlugAndLang("about", "en")).thenReturn(Optional.empty());
        when(sitePageRepository.findBySlugAndLang("about", "ru"))
                .thenReturn(Optional.of(page("about", "ru", "О школе", "<p>Миссия</p>")));

        SitePageView view = service().getPage("about", ContentLanguage.EN);

        assertEquals("О школе", view.getTitle());
    }

    @Test
    void unknownPageReturnsNull() {
        when(sitePageRepository.findBySlugAndLang("nope", "ru")).thenReturn(Optional.empty());

        assertNull(service().getPage("nope", ContentLanguage.RU));
    }

    @Test
    void savingRemovesDangerousHtmlAndCreatesTranslation() {
        when(sitePageRepository.findBySlugAndLang("legal-privacy", "ru"))
                .thenReturn(Optional.of(page("legal-privacy", "ru", "Политика", "<p>Текст</p>")));
        when(sitePageRepository.findBySlugAndLang("legal-privacy", "en")).thenReturn(Optional.empty());
        SitePageForm form = new SitePageForm();
        form.setTitle("  Privacy policy ");
        form.setContent("<p onclick=\"alert(1)\">Hello</p><script>alert(1)</script>");

        service().save("legal-privacy", ContentLanguage.EN, form);

        ArgumentCaptor<SitePage> captor = ArgumentCaptor.forClass(SitePage.class);
        verify(sitePageRepository).save(captor.capture());
        SitePage saved = captor.getValue();
        assertEquals("legal-privacy", saved.getSlug());
        assertEquals("en", saved.getLang());
        assertEquals("Privacy policy", saved.getTitle());
        assertTrue(saved.getContent().contains("Hello"));
        assertFalse(saved.getContent().contains("script"));
        assertFalse(saved.getContent().contains("onclick"));
    }

    @Test
    void savingUnknownPageIsRejected() {
        when(sitePageRepository.findBySlugAndLang("nope", "ru")).thenReturn(Optional.empty());
        SitePageForm form = new SitePageForm();
        form.setTitle("Title");

        assertThrows(ResponseStatusException.class, () -> service().save("nope", ContentLanguage.RU, form));
        verify(sitePageRepository, never()).save(any());
    }

    @Test
    void photoIsTakenFromRussianPage() {
        SitePage base = page("expert", "ru", "Зарина Осмоналиева", "<p>Био</p>");
        base.setImageUrl("/uploads/covers/photo.jpg");
        SitePage ky = page("expert", "ky", "Зарина Осмоналиева", "<p>Био</p>");
        ky.setSubtitle("Brain Ecology негиздөөчүсү");
        when(sitePageRepository.findBySlugAndLang("expert", "ru")).thenReturn(Optional.of(base));
        when(sitePageRepository.findBySlugAndLang("expert", "ky")).thenReturn(Optional.of(ky));

        SitePageView view = service().getPage("expert", ContentLanguage.KY);

        assertEquals("Brain Ecology негиздөөчүсү", view.getSubtitle());
        assertEquals("/uploads/covers/photo.jpg", view.getImageUrl());
    }

    @Test
    void newPhotoIsSavedToRussianPage() {
        SitePage base = page("expert", "ru", "Эксперт", "<p>Текст</p>");
        when(sitePageRepository.findBySlugAndLang("expert", "ru")).thenReturn(Optional.of(base));
        when(sitePageRepository.findBySlugAndLang("expert", "en")).thenReturn(Optional.empty());
        SitePageForm form = new SitePageForm();
        form.setTitle("Expert");
        form.setSubtitle("  Founder  ");
        form.setImageUrl("/uploads/covers/new.jpg");

        service().save("expert", ContentLanguage.EN, form);

        assertEquals("/uploads/covers/new.jpg", base.getImageUrl());
        ArgumentCaptor<SitePage> captor = ArgumentCaptor.forClass(SitePage.class);
        verify(sitePageRepository, times(2)).save(captor.capture());
        assertEquals("Founder", captor.getAllValues().get(0).getSubtitle());
    }

    private SitePage page(String slug, String lang, String title, String content) {
        return SitePage.builder().slug(slug).lang(lang).title(title).content(content).build();
    }
}

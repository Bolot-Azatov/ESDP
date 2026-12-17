package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.SitePageForm;
import org.test.esdp.dto.SitePageView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.SitePage;
import org.test.esdp.repository.SitePageRepository;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.SitePageService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SitePageServiceImpl implements SitePageService {

    private final SitePageRepository sitePageRepository;
    private final MarkdownService markdownService;

    @Override
    @Transactional(readOnly = true)
    public List<SitePage> findAll() {
        return sitePageRepository.findByLangOrderByIdAsc(ContentLanguage.BASE.getCode());
    }

    @Override
    @Transactional(readOnly = true)
    public SitePageView getPage(String slug, ContentLanguage language) {
        Optional<SitePage> base = sitePageRepository.findBySlugAndLang(slug, ContentLanguage.BASE.getCode());
        Optional<SitePage> page = sitePageRepository.findBySlugAndLang(slug, language.getCode());
        if (page.isEmpty()) {
            page = base;
        }
        if (page.isEmpty()) {
            return null;
        }
        String imageUrl = null;
        if (base.isPresent()) {
            imageUrl = base.get().getImageUrl();
        }
        return new SitePageView(
                page.get().getTitle(),
                markdownService.toHtml(page.get().getContent()),
                page.get().getSubtitle(),
                page.get().getSummary(),
                imageUrl
        );
    }

    @Override
    @Transactional(readOnly = true)
    public SitePageForm getForm(String slug, ContentLanguage language) {
        SitePage base = getBase(slug);
        SitePage page = sitePageRepository.findBySlugAndLang(slug, language.getCode()).orElse(base);
        SitePageForm form = new SitePageForm();
        form.setTitle(page.getTitle());
        form.setSubtitle(page.getSubtitle());
        form.setSummary(page.getSummary());
        form.setContent(page.getContent());
        form.setImageUrl(base.getImageUrl());
        return form;
    }

    @Override
    @Transactional
    public void save(String slug, ContentLanguage language, SitePageForm form) {
        SitePage base = getBase(slug);
        SitePage page = sitePageRepository.findBySlugAndLang(slug, language.getCode())
                .orElse(SitePage.builder()
                        .slug(slug)
                        .lang(language.getCode())
                        .build());
        page.setTitle(form.getTitle().trim());
        page.setSubtitle(clean(form.getSubtitle()));
        page.setSummary(clean(form.getSummary()));
        page.setContent(markdownService.toHtml(form.getContent()));
        sitePageRepository.save(page);

        if (form.getImageUrl() != null && !form.getImageUrl().isBlank()) {
            base.setImageUrl(form.getImageUrl());
            sitePageRepository.save(base);
        }
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private SitePage getBase(String slug) {
        return sitePageRepository.findBySlugAndLang(slug, ContentLanguage.BASE.getCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Страница не найдена"));
    }
}

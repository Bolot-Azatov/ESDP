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
        Optional<SitePage> page = sitePageRepository.findBySlugAndLang(slug, language.getCode());
        if (page.isEmpty()) {
            page = sitePageRepository.findBySlugAndLang(slug, ContentLanguage.BASE.getCode());
        }
        if (page.isEmpty()) {
            return null;
        }
        return new SitePageView(page.get().getTitle(), markdownService.toHtml(page.get().getContent()));
    }

    @Override
    @Transactional(readOnly = true)
    public SitePageForm getForm(String slug, ContentLanguage language) {
        SitePage base = getBase(slug);
        SitePage page = sitePageRepository.findBySlugAndLang(slug, language.getCode()).orElse(base);
        SitePageForm form = new SitePageForm();
        form.setTitle(page.getTitle());
        form.setContent(page.getContent());
        return form;
    }

    @Override
    @Transactional
    public void save(String slug, ContentLanguage language, SitePageForm form) {
        getBase(slug);
        SitePage page = sitePageRepository.findBySlugAndLang(slug, language.getCode())
                .orElse(SitePage.builder()
                        .slug(slug)
                        .lang(language.getCode())
                        .build());
        page.setTitle(form.getTitle().trim());
        page.setContent(markdownService.toHtml(form.getContent()));
        sitePageRepository.save(page);
    }

    private SitePage getBase(String slug) {
        return sitePageRepository.findBySlugAndLang(slug, ContentLanguage.BASE.getCode())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Страница не найдена"));
    }
}

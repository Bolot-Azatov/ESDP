package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ArticleForm;
import org.test.esdp.model.Article;
import org.test.esdp.repository.ArticleRepository;
import org.test.esdp.service.ArticleService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleServiceImpl implements ArticleService {

    private static final int PAGE_SIZE = 9;

    private final ArticleRepository articleRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public Page<Article> findPublishedPage(int requestedPage) {
        return findPublishedPage(null, requestedPage);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> findPublishedPage(Article.Rubric rubric, int requestedPage) {
        Page<Article> firstPage = loadPublishedPage(rubric, 0);

        int lastPage = Math.max(0, firstPage.getTotalPages() - 1);
        int safePage = Math.max(0, Math.min(requestedPage, lastPage));

        if (safePage == 0) {
            return firstPage;
        }

        return loadPublishedPage(rubric, safePage);
    }

    private Page<Article> loadPublishedPage(Article.Rubric rubric, int page) {
        PageRequest pageable = PageRequest.of(page, PAGE_SIZE);
        if (rubric == null) {
            return articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(pageable);
        }
        return articleRepository.findByIsPublishedTrueAndRubricOrderByPublishedAtDesc(rubric, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Article getPublished(Long id) {
        return articleRepository.findByIdAndIsPublishedTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статья не найдена"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Article> getRelated(Long id) {
        List<Article> related = new ArrayList<>();
        for (Article article : articleRepository.findTop4ByIsPublishedTrueOrderByPublishedAtDesc()) {
            if (!article.getId().equals(id) && related.size() < 3) {
                related.add(article);
            }
        }
        return related;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> getArticles(int page, int size) {
        Sort sort = Sort.by("createdAt").descending().and(Sort.by("id").descending());
        Page<Article> articles = articleRepository.findAll(PageRequest.of(Math.max(page, 0), size, sort));

        if (articles.getTotalPages() > 0 && page >= articles.getTotalPages()) {
            articles = articleRepository.findAll(PageRequest.of(articles.getTotalPages() - 1, size, sort));
        }

        return articles;
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleForm toForm(Long articleId) {
        Article article = findArticle(articleId);

        ArticleForm form = new ArticleForm();
        form.setTitle(article.getTitle());
        form.setSummary(article.getSummary());
        form.setContent(article.getContent());
        form.setCoverUrl(article.getCoverUrl());
        form.setIsPublished(article.getIsPublished());
        form.setRubric(article.getRubric());
        return form;
    }

    @Override
    @Transactional
    public Article create(ArticleForm form) {
        Article article = new Article();
        fillArticle(article, form);
        articleRepository.save(article);
        log.info("Создана статья id={} «{}»", article.getId(), article.getTitle());
        return article;
    }

    @Override
    @Transactional
    public void update(Long articleId, ArticleForm form) {
        Article article = findArticle(articleId);
        fillArticle(article, form);
        articleRepository.save(article);
        log.info("Изменена статья id={} «{}»", article.getId(), article.getTitle());
    }

    @Override
    @Transactional
    public void togglePublish(Long articleId) {
        Article article = findArticle(articleId);
        boolean published = Boolean.TRUE.equals(article.getIsPublished());
        setPublished(article, !published);
        articleRepository.save(article);
        log.info("Статья id={} теперь {}", articleId, published ? "черновик" : "опубликована");
    }

    private void fillArticle(Article article, ArticleForm form) {
        article.setTitle(form.getTitle().trim());
        article.setSummary(emptyToNull(form.getSummary()));
        article.setContent(form.getContent().trim());
        article.setCoverUrl(emptyToNull(form.getCoverUrl()));
        article.setRubric(form.getRubric());
        setPublished(article, Boolean.TRUE.equals(form.getIsPublished()));
    }

    private void setPublished(Article article, boolean published) {
        article.setIsPublished(published);
        if (published && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now(clock));
        }
    }

    private Article findArticle(Long articleId) {
        return articleRepository.findById(articleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Статья не найдена"));
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

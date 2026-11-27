package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.ArticleForm;
import org.test.esdp.model.Article;

public interface ArticleService {

    Page<Article> findPublishedPage(int requestedPage);

    Article getPublished(Long id);

    Page<Article> getArticles(int page, int size);

    ArticleForm toForm(Long articleId);

    Article create(ArticleForm form);

    void update(Long articleId, ArticleForm form);

    void togglePublish(Long articleId);

    Page<Article> findPublishedPage(Article.Rubric rubric, int requestedPage);
}

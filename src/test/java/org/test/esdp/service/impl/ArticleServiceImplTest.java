package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.ArticleForm;
import org.test.esdp.model.Article;
import org.test.esdp.repository.ArticleRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceImplTest {

    @Mock
    private ArticleRepository articleRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private ArticleServiceImpl service;

    private Page<Article> page(int number, long total) {
        return new PageImpl<>(List.of(new Article()), PageRequest.of(number, 9), total);
    }

    private ArticleForm form(Boolean published) {
        ArticleForm form = new ArticleForm();
        form.setTitle("  Сон и мозг  ");
        form.setSummary(" ");
        form.setContent("  Текст статьи  ");
        form.setCoverUrl(null);
        form.setIsPublished(published);
        return form;
    }

    @Test
    void firstPageReturnedWithoutSecondQuery() {
        Page<Article> first = page(0, 20);
        when(articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(PageRequest.of(0, 9))).thenReturn(first);

        assertSame(first, service.findPublishedPage(-1));
        verify(articleRepository, times(1)).findByIsPublishedTrueOrderByPublishedAtDesc(any(Pageable.class));
    }

    @Test
    void relatedSkipsCurrentArticleAndKeepsThree() {
        List<Article> latest = List.of(article(1L), article(2L), article(3L), article(4L));
        when(articleRepository.findTop4ByIsPublishedTrueOrderByPublishedAtDesc()).thenReturn(latest);

        List<Article> related = service.getRelated(2L);

        assertEquals(List.of(latest.get(0), latest.get(2), latest.get(3)), related);
    }

    @Test
    void relatedHasOnlyThreeWhenCurrentIsOld() {
        List<Article> latest = List.of(article(1L), article(2L), article(3L), article(4L));
        when(articleRepository.findTop4ByIsPublishedTrueOrderByPublishedAtDesc()).thenReturn(latest);

        assertEquals(3, service.getRelated(99L).size());
    }

    @Test
    void relatedIsEmptyWhenNoOtherArticles() {
        when(articleRepository.findTop4ByIsPublishedTrueOrderByPublishedAtDesc()).thenReturn(List.of(article(5L)));

        assertTrue(service.getRelated(5L).isEmpty());
    }

    private Article article(Long id) {
        Article article = new Article();
        article.setId(id);
        return article;
    }

    @Test
    void tooBigPageGoesToLastPage() {
        Page<Article> last = page(2, 20);
        when(articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(PageRequest.of(0, 9))).thenReturn(page(0, 20));
        when(articleRepository.findByIsPublishedTrueOrderByPublishedAtDesc(PageRequest.of(2, 9))).thenReturn(last);

        assertSame(last, service.findPublishedPage(50));
    }

    @Test
    void getPublishedReturnsArticle() {
        Article article = Article.builder().title("Статья").build();
        when(articleRepository.findByIdAndIsPublishedTrue(3L)).thenReturn(Optional.of(article));

        assertSame(article, service.getPublished(3L));
    }

    @Test
    void draftArticleGives404() {
        when(articleRepository.findByIdAndIsPublishedTrue(3L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.getPublished(3L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void adminListGoesToLastPageWhenTooFar() {
        Page<Article> tooFar = new PageImpl<>(Collections.emptyList(), PageRequest.of(4, 10), 15);
        Page<Article> last = new PageImpl<>(List.of(new Article()), PageRequest.of(1, 10), 15);
        when(articleRepository.findAll(any(Pageable.class))).thenReturn(tooFar, last);

        assertSame(last, service.getArticles(4, 10));
    }

    @Test
    void adminListEmptyStaysOnFirstPage() {
        Page<Article> empty = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(articleRepository.findAll(any(Pageable.class))).thenReturn(empty);

        assertSame(empty, service.getArticles(0, 10));
        verify(articleRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void toFormCopiesFields() {
        Article article = Article.builder().title("Статья").summary("Кратко").content("Текст")
                .coverUrl("/c.png").isPublished(true).build();
        when(articleRepository.findById(3L)).thenReturn(Optional.of(article));

        ArticleForm form = service.toForm(3L);

        assertEquals("Статья", form.getTitle());
        assertEquals("Кратко", form.getSummary());
        assertEquals("Текст", form.getContent());
        assertEquals("/c.png", form.getCoverUrl());
        assertTrue(form.getIsPublished());
    }

    @Test
    void createDraftTrimsAndHasNoPublishDate() {
        Article article = service.create(form(false));

        verify(articleRepository).save(article);
        assertEquals("Сон и мозг", article.getTitle());
        assertEquals("Текст статьи", article.getContent());
        assertNull(article.getSummary());
        assertNull(article.getCoverUrl());
        assertFalse(article.getIsPublished());
        assertNull(article.getPublishedAt());
    }

    @Test
    void createPublishedSetsPublishDate() {
        Article article = service.create(form(true));

        assertTrue(article.getIsPublished());
        assertEquals(LocalDateTime.now(clock), article.getPublishedAt());
    }

    @Test
    void updateKeepsOldPublishDate() {
        LocalDateTime published = LocalDateTime.of(2026, 10, 1, 12, 0);
        Article article = Article.builder().title("Старая").isPublished(true).publishedAt(published).build();
        when(articleRepository.findById(3L)).thenReturn(Optional.of(article));

        service.update(3L, form(true));

        verify(articleRepository).save(article);
        assertEquals("Сон и мозг", article.getTitle());
        assertEquals(published, article.getPublishedAt());
    }

    @Test
    void updateUnknownArticleDoesNotSave() {
        when(articleRepository.findById(9L)).thenReturn(Optional.empty());
        ArticleForm form = form(true);

        assertThrows(ResponseStatusException.class, () -> service.update(9L, form));
        verify(articleRepository, never()).save(any());
    }

    @Test
    void togglePublishSwitchesState() {
        Article article = Article.builder().title("Статья").isPublished(false).build();
        when(articleRepository.findById(3L)).thenReturn(Optional.of(article));

        service.togglePublish(3L);
        assertTrue(article.getIsPublished());
        assertEquals(LocalDateTime.now(clock), article.getPublishedAt());

        service.togglePublish(3L);
        assertFalse(article.getIsPublished());
        verify(articleRepository, times(2)).save(article);
    }

    @Test
    void filteredByRubricCallsRubricQuery() {
        Page<Article> sleepPage = page(0, 5);
        when(articleRepository.findByIsPublishedTrueAndRubricOrderByPublishedAtDesc(
                Article.Rubric.SLEEP, PageRequest.of(0, 9))).thenReturn(sleepPage);

        assertSame(sleepPage, service.findPublishedPage(Article.Rubric.SLEEP, 0));
        verify(articleRepository, never()).findByIsPublishedTrueOrderByPublishedAtDesc(any());
    }

    @Test
    void createAndToFormKeepRubric() {
        ArticleForm form = form(true);
        form.setRubric(Article.Rubric.STRESS);

        Article created = service.create(form);

        assertEquals(Article.Rubric.STRESS, created.getRubric());

        when(articleRepository.findById(5L)).thenReturn(Optional.of(created));
        assertEquals(Article.Rubric.STRESS, service.toForm(5L).getRubric());
    }
}
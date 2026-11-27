package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Article;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    Page<Article> findByIsPublishedTrueOrderByPublishedAtDesc(Pageable pageable);

    Optional<Article> findByIdAndIsPublishedTrue(Long id);

    List<Article> findTop4ByIsPublishedTrueOrderByPublishedAtDesc();
    Page<Article> findByIsPublishedTrueAndRubricOrderByPublishedAtDesc(Article.Rubric rubric, Pageable pageable);
}

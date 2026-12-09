package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.SitePage;

import java.util.List;
import java.util.Optional;

public interface SitePageRepository extends JpaRepository<SitePage, Long> {

    Optional<SitePage> findBySlugAndLang(String slug, String lang);

    List<SitePage> findByLangOrderByIdAsc(String lang);
}

package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.test.esdp.model.SitePage;

import java.util.List;
import java.util.Optional;

public interface SitePageRepository extends JpaRepository<SitePage, Long> {

    Optional<SitePage> findBySlugAndLang(String slug, String lang);

    List<SitePage> findByLangOrderByIdAsc(String lang);

    @Query(value = "select cast(t as text) from courses t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from course_translations t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from module_items t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from module_item_translations t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from articles t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from products t where cast(t as text) like '%uploads/content/%' "
            + "union all select cast(t as text) from site_pages t where cast(t as text) like '%uploads/content/%'",
            nativeQuery = true)
    List<String> findTextsWithContentFiles();
}

package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query(value = "select (select count(*) from courses t where cast(t as text) like :pattern) "
            + "+ (select count(*) from course_translations t where cast(t as text) like :pattern) "
            + "+ (select count(*) from modules t where cast(t as text) like :pattern) "
            + "+ (select count(*) from module_translations t where cast(t as text) like :pattern) "
            + "+ (select count(*) from module_items t where cast(t as text) like :pattern) "
            + "+ (select count(*) from module_item_translations t where cast(t as text) like :pattern) "
            + "+ (select count(*) from articles t where cast(t as text) like :pattern) "
            + "+ (select count(*) from products t where cast(t as text) like :pattern) "
            + "+ (select count(*) from site_pages t where cast(t as text) like :pattern) "
            + "+ (select count(*) from certificates t where cast(t as text) like :pattern) "
            + "+ (select count(*) from practice_submissions t where cast(t as text) like :pattern) "
            + "+ (select count(*) from thread_messages t where cast(t as text) like :pattern) "
            + "+ (select count(*) from users t where cast(t as text) like :pattern)",
            nativeQuery = true)
    Long countRowsMentioning(@Param("pattern") String pattern);
}

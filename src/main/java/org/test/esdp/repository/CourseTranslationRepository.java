package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.CourseTranslation;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CourseTranslationRepository extends JpaRepository<CourseTranslation, Long> {

    Optional<CourseTranslation> findByCourseIdAndLang(Long courseId, String lang);

    List<CourseTranslation> findByCourseId(Long courseId);

    List<CourseTranslation> findByCourseIdInAndLang(Collection<Long> courseIds, String lang);
}

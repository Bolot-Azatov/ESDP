
package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByIsPublishedTrueOrderBySortOrderAsc();

    Optional<Course> findByIdAndIsPublishedTrue(Long id);

    List<Course> findAllByOrderBySortOrderAsc();

    Page<Course> findByIsPublishedTrueOrderBySortOrderAsc(
            Pageable pageable
    );

    Page<Course> findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(
            String code,
            Pageable pageable
    );
}

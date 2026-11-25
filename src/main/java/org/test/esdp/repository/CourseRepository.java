package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.test.esdp.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = "category")
    List<Course> findByIsPublishedTrueOrderBySortOrderAsc();

    Optional<Course> findByIdAndIsPublishedTrue(Long id);

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Course> findById(Long id);

    List<Course> findAllByOrderBySortOrderAsc();

    @EntityGraph(attributePaths = "category")
    Page<Course> findByIsPublishedTrueOrderBySortOrderAsc(
            Pageable pageable
    );

    @EntityGraph(attributePaths = "category")
    Page<Course> findByIsPublishedTrueAndCategoryCodeOrderBySortOrderAsc(
            String code,
            Pageable pageable
    );
}
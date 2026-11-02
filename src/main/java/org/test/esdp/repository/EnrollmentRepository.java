package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);
    List<Enrollment> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<Enrollment> findAllByOrderByCreatedAtDesc();

    List<Enrollment> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    Page<Enrollment> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );

    Page<Enrollment> findByCourseIdOrderByCreatedAtDesc(
            Long courseId,
            Pageable pageable
    );

}

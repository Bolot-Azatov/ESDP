package org.test.esdp.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.Enrollment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Enrollment e where e.id = :id")
    Optional<Enrollment> findByIdForUpdate(@Param("id") Long id);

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

    long countByStatusAndAccessEndDateAfter(Enrollment.Status status, LocalDateTime date);

    long countByStatusAndAccessEndDateAfterAndCreatedAtAfter(
            Enrollment.Status status,
            LocalDateTime endAfter,
            LocalDateTime createdAfter
    );

    long countByStatusAndAccessEndDateAfterAndAssignedCuratorIsNull(
            Enrollment.Status status,
            LocalDateTime date
    );
}
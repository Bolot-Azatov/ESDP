package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.PracticeSubmission;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PracticeSubmissionRepository extends JpaRepository<PracticeSubmission, Long> {

    Optional<PracticeSubmission> findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDesc(
            Long enrollmentId,
            Long itemId
    );

    List<PracticeSubmission> findByStatusOrderByCreatedAtAsc(
            PracticeSubmission.ReviewStatus status
    );

    List<PracticeSubmission> findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
            Long curatorId,
            PracticeSubmission.ReviewStatus status
    );

    List<PracticeSubmission> findTop5ByStatusOrderByCreatedAtAsc(PracticeSubmission.ReviewStatus status);

    List<PracticeSubmission> findTop5ByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
            Long curatorId, PracticeSubmission.ReviewStatus status);

    List<PracticeSubmission> findByEnrollmentIdOrderByCreatedAtDesc(
            Long enrollmentId
    );

    // Ответы на практики по всем курсам ученика одним запросом, сразу с уроками (SCRUM-614)
    @EntityGraph(attributePaths = "moduleItem")
    List<PracticeSubmission> findByEnrollmentIdInOrderByCreatedAtDesc(
            Collection<Long> enrollmentIds
    );

    Page<PracticeSubmission> findByStatus(
            PracticeSubmission.ReviewStatus status,
            Pageable pageable
    );

    long countByStatus(PracticeSubmission.ReviewStatus status);

    long countByEnrollmentAssignedCuratorIdAndStatus(
            Long curatorId,
            PracticeSubmission.ReviewStatus status
    );

    Page<PracticeSubmission> findByEnrollmentAssignedCuratorIdAndStatus(
            Long curatorId,
            PracticeSubmission.ReviewStatus status,
            Pageable pageable
    );

    // «Мои практики» (128.1): урок, модуль, курс и куратор подгружаются одним запросом, без N+1
    @Query(value = "select s from PracticeSubmission s "
            + "join fetch s.moduleItem i join fetch i.module m join fetch m.course c "
            + "left join fetch s.reviewedBy "
            + "where s.enrollment.user.id = :userId "
            + "and (:courseId is null or c.id = :courseId) "
            + "and (:status is null or s.status = :status)",
            countQuery = "select count(s) from PracticeSubmission s "
                    + "where s.enrollment.user.id = :userId "
                    + "and (:courseId is null or s.moduleItem.module.course.id = :courseId) "
                    + "and (:status is null or s.status = :status)")
    Page<PracticeSubmission> findStudentPractices(@Param("userId") Long userId,
                                                  @Param("courseId") Long courseId,
                                                  @Param("status") PracticeSubmission.ReviewStatus status,
                                                  Pageable pageable);

    // Количество работ ученика по статусам (128.6): строки [статус, количество]
    @Query("select s.status, count(s) from PracticeSubmission s "
            + "where s.enrollment.user.id = :userId "
            + "and (:courseId is null or s.moduleItem.module.course.id = :courseId) "
            + "group by s.status")
    List<Object[]> countStudentPracticesByStatus(@Param("userId") Long userId,
                                                 @Param("courseId") Long courseId);

    // Непрочитанные рецензии для бейджа в меню (128.5)
    long countByEnrollmentUserIdAndFeedbackViewedFalse(Long userId);

    @Query("select distinct s.moduleItem.id from PracticeSubmission s "
            + "where s.enrollment.id = :enrollmentId and s.status = :status")
    List<Long> findItemIdsByStatus(@Param("enrollmentId") Long enrollmentId,
                                   @Param("status") PracticeSubmission.ReviewStatus status);
}
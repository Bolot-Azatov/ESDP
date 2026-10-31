package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.PracticeSubmission;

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

    List<PracticeSubmission> findByEnrollmentIdOrderByCreatedAtDesc(
            Long enrollmentId
    );

    Page<PracticeSubmission> findByStatus(
            PracticeSubmission.ReviewStatus status,
            Pageable pageable
    );

    Page<PracticeSubmission> findByEnrollmentAssignedCuratorIdAndStatus(
            Long curatorId,
            PracticeSubmission.ReviewStatus status,
            Pageable pageable
    );
}
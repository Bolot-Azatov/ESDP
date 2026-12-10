package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.QuizAttempt;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(Long enrollmentId, Long moduleItemId);

    long countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
            Long enrollmentId, Long moduleItemId, LocalDateTime since);

    Optional<QuizAttempt> findFirstByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
            Long enrollmentId, Long moduleItemId, LocalDateTime since);

    boolean existsByEnrollmentIdAndModuleItemIdAndPassedTrue(Long enrollmentId, Long moduleItemId);

    @Query("select a.moduleItem.id, max(a.scorePercent) from QuizAttempt a "
            + "where a.enrollment.id = :enrollmentId group by a.moduleItem.id")
    List<Object[]> findBestPercentByItem(@Param("enrollmentId") Long enrollmentId);
}


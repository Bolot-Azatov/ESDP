package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.test.esdp.model.DiagnosticSubmission;

import java.util.List;
import java.util.Optional;

public interface DiagnosticSubmissionRepository extends JpaRepository<DiagnosticSubmission, Long> {

    Optional<DiagnosticSubmission> findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(
            Long userId,
            Long itemId
    );

    @Query("select s from DiagnosticSubmission s "
            + "join fetch s.moduleItem i join fetch i.module m "
            + "where s.user.id = :userId and m.course.id = :courseId "
            + "order by s.createdAt desc, s.id desc")
    List<DiagnosticSubmission> findHistory(@Param("userId") Long userId, @Param("courseId") Long courseId);
}

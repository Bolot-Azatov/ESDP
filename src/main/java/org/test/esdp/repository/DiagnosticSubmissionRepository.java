package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.DiagnosticSubmission;

import java.util.Optional;

public interface DiagnosticSubmissionRepository extends JpaRepository<DiagnosticSubmission, Long> {

    Optional<DiagnosticSubmission> findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(
            Long userId,
            Long itemId
    );
}

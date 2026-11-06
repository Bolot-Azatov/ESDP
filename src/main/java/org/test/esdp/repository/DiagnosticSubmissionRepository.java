package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.DiagnosticSubmission;

public interface DiagnosticSubmissionRepository extends JpaRepository<DiagnosticSubmission, Long> {
}

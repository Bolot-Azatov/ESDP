package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.QuizAttempt;

import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Optional<QuizAttempt> findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(Long enrollmentId, Long moduleItemId);
}

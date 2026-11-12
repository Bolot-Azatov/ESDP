package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.StateAssessment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StateAssessmentRepository extends JpaRepository<StateAssessment, Long> {

    Optional<StateAssessment> findByUserIdAndAssessmentDate(Long userId, LocalDate date);

    Page<StateAssessment> findByUserIdOrderByAssessmentDateDesc(Long userId, Pageable pageable);

    List<StateAssessment> findByUserIdAndAssessmentDateBetween(Long userId, LocalDate from, LocalDate to);

    Optional<StateAssessment> findFirstByUserIdOrderByAssessmentDateAsc(Long userId);
}
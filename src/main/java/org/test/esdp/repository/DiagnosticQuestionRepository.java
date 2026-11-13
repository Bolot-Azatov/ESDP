package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.DiagnosticQuestion;

import java.util.List;

public interface DiagnosticQuestionRepository extends JpaRepository<DiagnosticQuestion, Long> {

    List<DiagnosticQuestion> findByModuleItemIdOrderByOrderIndexAscIdAsc(Long moduleItemId);
}

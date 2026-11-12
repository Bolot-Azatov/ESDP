package org.test.esdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.QuizQuestion;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByModuleItemIdOrderByOrderIndexAscIdAsc(Long moduleItemId);
}

package org.test.esdp.service;

import org.test.esdp.dto.QuizQuestionForm;
import org.test.esdp.dto.QuizView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.QuizAttempt;
import org.test.esdp.model.QuizQuestion;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Map;

public interface QuizService {

    ModuleItem getControlItem(Long itemId);

    List<QuizQuestion> getQuestions(Long itemId);

    void addQuestion(Long itemId, QuizQuestionForm form);

    Long deleteQuestion(Long questionId);

    QuizView buildQuiz(ModuleItem item, Enrollment enrollment);

    QuizAttempt submit(User user, Long courseId, Long itemId, Map<Long, Long> answers);
}

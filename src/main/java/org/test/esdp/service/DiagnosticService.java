package org.test.esdp.service;

import org.test.esdp.dto.DiagnosticQuestionForm;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.model.DiagnosticQuestion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Map;

public interface DiagnosticService {

    List<DiagnosticQuestion> getQuestions(Long itemId);

    List<DiagnosticQuestionForm> toForms(Long itemId);

    void saveQuestions(ModuleItem item, List<DiagnosticQuestionForm> forms);

    int maxScore(List<DiagnosticQuestion> questions);

    DiagnosticTestView buildTest(ModuleItem item, User user);

    void submitTest(User user, Long courseId, Long itemId, Map<Long, Long> answers);
}

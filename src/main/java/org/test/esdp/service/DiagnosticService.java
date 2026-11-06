package org.test.esdp.service;

import org.test.esdp.dto.DiagnosticQuestion;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.dto.ItemText;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Map;

public interface DiagnosticService {

    List<DiagnosticQuestion> parseQuestions(String content);

    DiagnosticTestView buildTest(ModuleItem item, ItemText text, User user);

    void submitTest(User user, Long courseId, Long itemId, Map<Integer, Integer> answers);
}

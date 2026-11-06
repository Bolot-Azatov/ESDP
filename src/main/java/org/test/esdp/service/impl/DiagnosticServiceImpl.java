package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.DiagnosticOption;
import org.test.esdp.dto.DiagnosticQuestion;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.dto.ItemText;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.DiagnosticService;
import org.test.esdp.service.MarkdownService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DiagnosticServiceImpl implements DiagnosticService {

    private static final int MAX_OPTION_SCORE = 3;
    private static final Pattern NUMBER_PREFIX = Pattern.compile("^\\s*\\d+[.)](\\s+|$)");

    private final MarkdownService markdownService;
    private final MessageSourceAccessor messages;

    @Override
    public List<DiagnosticQuestion> parseQuestions(String content) {
        List<DiagnosticQuestion> questions = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return questions;
        }

        List<DiagnosticOption> options = options();
        for (String line : content.split("\\R")) {
            String text = markdownService.toPlainText(NUMBER_PREFIX.matcher(line).replaceFirst(""));
            if (!text.isBlank()) {
                questions.add(new DiagnosticQuestion(questions.size() + 1, text, options));
            }
        }
        return questions;
    }

    @Override
    public DiagnosticTestView buildTest(ModuleItem item, ItemText text, User user) {
        List<DiagnosticQuestion> questions = parseQuestions(text.getContent());
        return new DiagnosticTestView(item.getId(), text.getTitle(), questions,
                null, questions.size() * MAX_OPTION_SCORE, false);
    }

    private List<DiagnosticOption> options() {
        List<DiagnosticOption> options = new ArrayList<>();
        for (int score = 0; score <= MAX_OPTION_SCORE; score++) {
            options.add(new DiagnosticOption(score, messages.getMessage("diagnostic.option." + score)));
        }
        return options;
    }
}

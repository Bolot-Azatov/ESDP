package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.MessageSourceAccessor;
import org.test.esdp.dto.DiagnosticQuestion;
import org.test.esdp.service.MarkdownService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DiagnosticServiceImplTest {

    private static final String QUESTIONS = "1. Мне трудно уснуть\n\n2) Я устаю к обеду\n   \nУ меня болит голова";

    @Mock
    private MarkdownService markdownService;
    @Mock
    private MessageSourceAccessor messages;

    @InjectMocks
    private DiagnosticServiceImpl diagnosticService;

    @BeforeEach
    void setUp() {
        when(markdownService.toPlainText(anyString())).thenAnswer(call -> call.getArgument(0, String.class).trim());
        when(messages.getMessage(anyString())).thenAnswer(call -> call.getArgument(0, String.class));
    }

    @Test
    void everyNonEmptyLineBecomesNumberedQuestion() {
        List<DiagnosticQuestion> questions = diagnosticService.parseQuestions(QUESTIONS);

        assertEquals(3, questions.size());
        assertEquals("Мне трудно уснуть", questions.get(0).getText());
        assertEquals("Я устаю к обеду", questions.get(1).getText());
        assertEquals(3, questions.get(2).getNumber());
        assertEquals(4, questions.get(0).getOptions().size());
        assertEquals("diagnostic.option.3", questions.get(0).getOptions().get(3).getLabel());
    }

    @Test
    void emptyContentGivesNoQuestions() {
        assertTrue(diagnosticService.parseQuestions(null).isEmpty());
        assertTrue(diagnosticService.parseQuestions(" \n \n").isEmpty());
    }
}

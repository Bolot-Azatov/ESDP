package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.MessageSourceAccessor;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.DiagnosticQuestion;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.DiagnosticLevel;
import org.test.esdp.model.DiagnosticSubmission;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProgressService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DiagnosticServiceImplTest {

    private static final String QUESTIONS = "1. Мне трудно уснуть\n\n2) Я устаю к обеду\n   \nУ меня болит голова";

    @Mock
    private DiagnosticSubmissionRepository diagnosticSubmissionRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private ProgressService progressService;
    @Mock
    private ContentTranslationService contentTranslationService;
    @Mock
    private MarkdownService markdownService;
    @Mock
    private MessageSourceAccessor messages;

    @InjectMocks
    private DiagnosticServiceImpl diagnosticService;

    private User user;
    private Enrollment enrollment;
    private ModuleItem item;

    @BeforeEach
    void setUp() {
        when(markdownService.toPlainText(anyString())).thenAnswer(call -> call.getArgument(0, String.class).trim());
        when(messages.getMessage(anyString())).thenAnswer(call -> call.getArgument(0, String.class));

        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");

        enrollment = new Enrollment();
        enrollment.setUser(user);

        Course course = new Course();
        course.setId(5L);
        Module module = new Module();
        module.setCourse(course);

        item = ModuleItem.builder()
                .module(module)
                .title("Опросник")
                .itemType(ModuleItem.ItemType.DIAGNOSTIC)
                .orderIndex(1)
                .content(QUESTIONS)
                .build();
        item.setId(20L);

        CourseStructure structure = new CourseStructure(course, List.of(new ModuleView(module, List.of(item), 1)));
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(courseService.getItem(20L)).thenReturn(item);
        when(contentTranslationService.getTexts(any(), any())).thenReturn(new CourseTexts(ContentLanguage.RU, "Курс"));
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));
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

    @Test
    void levelFollowsPercentOfMaxScore() {
        assertEquals(DiagnosticLevel.LOW, DiagnosticLevel.of(4, 12));
        assertEquals(DiagnosticLevel.MODERATE, DiagnosticLevel.of(5, 12));
        assertEquals(DiagnosticLevel.MODERATE, DiagnosticLevel.of(8, 12));
        assertEquals(DiagnosticLevel.HIGH, DiagnosticLevel.of(9, 12));
        assertEquals(DiagnosticLevel.LOW, DiagnosticLevel.of(0, 0));
    }

    @Test
    void submitSavesScoreAnswersAndCompletesLesson() {
        diagnosticService.submitTest(user, 5L, 20L, Map.of(1, 3, 2, 0, 3, 2));

        ArgumentCaptor<DiagnosticSubmission> saved = ArgumentCaptor.forClass(DiagnosticSubmission.class);
        verify(diagnosticSubmissionRepository).save(saved.capture());
        assertEquals(5, saved.getValue().getTotalScore());
        assertEquals(9, saved.getValue().getMaxScore());
        assertEquals("{\"1\":3,\"2\":0,\"3\":2}", saved.getValue().getAnswersPayload());
        verify(progressService).completeItem(enrollment, item);
    }

    @Test
    void incompleteAnswersAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> diagnosticService.submitTest(user, 5L, 20L, Map.of(1, 3, 2, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> diagnosticService.submitTest(user, 5L, 20L, Map.of(1, 3, 2, 0, 3, 4)));

        verify(diagnosticSubmissionRepository, never()).save(any());
        verify(progressService, never()).completeItem(any(), any());
    }
}

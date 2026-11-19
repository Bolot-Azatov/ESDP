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
import org.test.esdp.dto.DiagnosticOptionForm;
import org.test.esdp.dto.DiagnosticQuestionForm;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Course;
import org.test.esdp.model.DiagnosticLevel;
import org.test.esdp.model.DiagnosticOption;
import org.test.esdp.model.DiagnosticQuestion;
import org.test.esdp.model.DiagnosticSubmission;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.DiagnosticQuestionRepository;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DiagnosticServiceImplTest {

    @Mock
    private DiagnosticSubmissionRepository diagnosticSubmissionRepository;
    @Mock
    private DiagnosticQuestionRepository diagnosticQuestionRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private ProgressService progressService;
    @Mock
    private MessageSourceAccessor messages;

    @InjectMocks
    private DiagnosticServiceImpl diagnosticService;

    private User user;
    private Enrollment enrollment;
    private ModuleItem item;

    @BeforeEach
    void setUp() {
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
                .build();
        item.setId(20L);

        DiagnosticQuestion scale = question(1L, "Мне трудно уснуть");
        option(scale, 11L, 0);
        option(scale, 12L, 1);
        option(scale, 13L, 2);
        option(scale, 14L, 3);

        DiagnosticQuestion yesNo = question(2L, "Я устаю к обеду");
        option(yesNo, 21L, 0);
        option(yesNo, 22L, 5);

        DiagnosticQuestion empty = question(3L, "Вопрос без вариантов");

        CourseStructure structure = new CourseStructure(course, List.of(new ModuleView(module, List.of(item), 1)));
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(courseService.getItem(20L)).thenReturn(item);
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));
        when(diagnosticQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(20L)).thenReturn(List.of(scale, yesNo, empty));
    }

    @Test
    void submitSumsChosenOptionScoresAndCompletesLesson() {
        diagnosticService.submitTest(user, 5L, 20L, Map.of(1L, 13L, 2L, 22L));

        ArgumentCaptor<DiagnosticSubmission> saved = ArgumentCaptor.forClass(DiagnosticSubmission.class);
        verify(diagnosticSubmissionRepository).save(saved.capture());
        assertEquals(7, saved.getValue().getTotalScore());
        assertEquals(8, saved.getValue().getMaxScore());
        assertEquals("{\"1\":13,\"2\":22}", saved.getValue().getAnswersPayload());
        assertEquals(DiagnosticLevel.HIGH, saved.getValue().getLevel());
        verify(progressService).completeItem(enrollment, item);
    }

    @Test
    void questionsWithoutOptionsAreNotShown() {
        DiagnosticTestView test = diagnosticService.buildTest(item, user);

        assertEquals(2, test.getQuestions().size());
        assertEquals(2, test.getQuestions().get(1).getNumber());
        assertEquals(8, test.getMaxScore());
    }

    @Test
    void alreadyPassedDiagnosticShowsSavedResult() {
        DiagnosticSubmission submission = DiagnosticSubmission.builder()
                .user(user)
                .moduleItem(item)
                .totalScore(7)
                .maxScore(8)
                .build();
        when(diagnosticSubmissionRepository.findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(1L, 20L))
                .thenReturn(Optional.of(submission));

        DiagnosticTestView test = diagnosticService.buildTest(item, user);

        assertTrue(test.isCompleted());
        assertEquals(7, test.getUserScore());
        assertEquals(8, test.getMaxScore());
        assertEquals(DiagnosticLevel.HIGH, test.getLevel());
        assertEquals(2, test.getQuestions().size());
    }

    @Test
    void notPassedDiagnosticHasNoScore() {
        when(diagnosticSubmissionRepository.findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(1L, 20L))
                .thenReturn(Optional.empty());

        DiagnosticTestView test = diagnosticService.buildTest(item, user);

        assertFalse(test.isCompleted());
        assertNull(test.getUserScore());
        assertNull(test.getLevel());
    }

    @Test
    void missingAnswerOrForeignOptionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> diagnosticService.submitTest(user, 5L, 20L, Map.of(1L, 13L)));
        assertThrows(IllegalArgumentException.class,
                () -> diagnosticService.submitTest(user, 5L, 20L, Map.of(1L, 22L, 2L, 21L)));

        verify(diagnosticSubmissionRepository, never()).save(any());
        verify(progressService, never()).completeItem(any(), any());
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
    void saveReplacesQuestionsAndSkipsEmptyRows() {
        DiagnosticQuestionForm sleep = new DiagnosticQuestionForm();
        sleep.setText("  Мне трудно уснуть  ");
        sleep.getOptions().add(new DiagnosticOptionForm("Нет", 0));
        sleep.getOptions().add(null);
        sleep.getOptions().add(new DiagnosticOptionForm(" Да ", 4));

        DiagnosticQuestionForm blank = new DiagnosticQuestionForm();
        blank.setText(" ");

        diagnosticService.saveQuestions(item, Arrays.asList(sleep, null, blank));

        verify(diagnosticQuestionRepository).deleteAll(any());
        ArgumentCaptor<DiagnosticQuestion> saved = ArgumentCaptor.forClass(DiagnosticQuestion.class);
        verify(diagnosticQuestionRepository, times(1)).save(saved.capture());
        assertEquals("Мне трудно уснуть", saved.getValue().getText());
        assertEquals(1, saved.getValue().getOrderIndex());
        assertEquals(2, saved.getValue().getOptions().size());
        assertEquals("Да", saved.getValue().getOptions().get(1).getText());
        assertEquals(4, saved.getValue().getMaxScore());
    }

    private DiagnosticQuestion question(Long id, String text) {
        DiagnosticQuestion question = DiagnosticQuestion.builder()
                .moduleItem(item)
                .text(text)
                .orderIndex(id.intValue())
                .build();
        question.setId(id);
        return question;
    }

    private void option(DiagnosticQuestion question, Long id, int score) {
        DiagnosticOption option = DiagnosticOption.builder()
                .question(question)
                .text("Вариант " + score)
                .score(score)
                .orderIndex(question.getOptions().size() + 1)
                .build();
        option.setId(id);
        question.getOptions().add(option);
    }
}

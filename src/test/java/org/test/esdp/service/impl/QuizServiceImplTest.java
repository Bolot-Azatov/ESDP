package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.test.esdp.repository.EnrollmentRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.MessageSourceAccessor;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.QuizView;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.QuizAttempt;
import org.test.esdp.model.QuizOption;
import org.test.esdp.model.QuizQuestion;
import org.test.esdp.model.User;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.QuizAttemptRepository;
import org.test.esdp.repository.QuizQuestionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class QuizServiceImplTest {

    private static final int QUESTION_COUNT = 10;

    @Mock
    private QuizQuestionRepository quizQuestionRepository;
    @Mock
    private QuizAttemptRepository quizAttemptRepository;
    @Mock
    private ModuleItemRepository moduleItemRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private ProgressService progressService;
    @Mock
    private MessageSourceAccessor messages;

    @InjectMocks
    private QuizServiceImpl quizService;

    private User user;
    private Enrollment enrollment;
    private ModuleItem item;
    private List<QuizQuestion> questions;

    @BeforeEach
    void setUp() {
        when(messages.getMessage(anyString())).thenAnswer(call -> call.getArgument(0, String.class));
        when(messages.getMessage(anyString(), any(Object[].class)))
                .thenAnswer(call -> call.getArgument(0, String.class));
        when(quizAttemptRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");

        enrollment = new Enrollment();
        enrollment.setId(8L);
        enrollment.setUser(user);

        Course course = new Course();
        course.setId(5L);
        Module module = new Module();
        module.setCourse(course);

        item = ModuleItem.builder()
                .module(module)
                .title("Итоговый тест")
                .itemType(ModuleItem.ItemType.CONTROL)
                .orderIndex(1)
                .build();
        item.setId(30L);

        questions = new ArrayList<>();
        for (long id = 1; id <= QUESTION_COUNT; id++) {
            questions.add(question(id));
        }

        CourseStructure structure = new CourseStructure(course, List.of(new ModuleView(module, List.of(item), 1)));
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(courseService.getItem(30L)).thenReturn(item);
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));
        when(enrollmentRepository.findByIdForUpdate(8L)).thenReturn(Optional.of(enrollment));
        when(quizQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(30L)).thenReturn(questions);
    }

    @Test
    void seventyPercentPassesAndCompletesItem() {
        QuizAttempt attempt = quizService.submit(user, 5L, 30L, answers(7));

        assertEquals(7, attempt.getCorrectCount());
        assertEquals(10, attempt.getTotalCount());
        assertEquals(70, attempt.getScorePercent());
        assertTrue(attempt.getPassed());
        verify(progressService).completeItem(enrollment, item);
    }

    @Test
    void enrollmentIsLockedBeforeAttemptLimitIsChecked() {
        quizService.submit(user, 5L, 30L, answers(7));

        InOrder inOrder = inOrder(enrollmentRepository, quizAttemptRepository);
        inOrder.verify(enrollmentRepository).findByIdForUpdate(8L);
        inOrder.verify(quizAttemptRepository).countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class));
        inOrder.verify(quizAttemptRepository).save(any());
    }

    @Test
    void belowPassSavesAttemptWithoutCompletingItem() {
        quizService.submit(user, 5L, 30L, answers(6));

        ArgumentCaptor<QuizAttempt> saved = ArgumentCaptor.forClass(QuizAttempt.class);
        verify(quizAttemptRepository).save(saved.capture());
        assertEquals(60, saved.getValue().getScorePercent());
        assertFalse(saved.getValue().getPassed());
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    void missingAnswerOrForeignOptionIsRejected() {
        Map<Long, Long> missing = answers(10);
        missing.remove(4L);
        assertThrows(IllegalArgumentException.class, () -> quizService.submit(user, 5L, 30L, missing));

        Map<Long, Long> foreign = answers(10);
        foreign.put(4L, correctOptionId(5L));
        assertThrows(IllegalArgumentException.class, () -> quizService.submit(user, 5L, 30L, foreign));

        verify(quizAttemptRepository, never()).save(any());
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    void fourthAttemptWithin24HoursIsRejectedBeforeSaving() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(3L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
                eq(8L), eq(30L), any(LocalDateTime.class)))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusHours(23), false)));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> quizService.submit(user, 5L, 30L, answers(7)));
        assertEquals("quiz.error.dailyLimit", error.getMessage());

        verify(quizAttemptRepository, never()).save(any());
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    void attemptBeforeTenMinutesIsRejected() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(1L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(8L, 30L))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusMinutes(2), false)));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> quizService.submit(user, 5L, 30L, answers(7)));
        assertEquals("quiz.error.cooldown", error.getMessage());
        verify(quizAttemptRepository, never()).save(any());
    }

    @Test
    void thirdAttemptAfterCooldownIsAllowed() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(2L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(8L, 30L))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusMinutes(11), false)));

        QuizAttempt result = quizService.submit(user, 5L, 30L, answers(7));

        assertEquals(70, result.getScorePercent());
        verify(quizAttemptRepository, times(1)).save(any());
    }

    @Test
    void attemptAfter24HoursIsAllowedAgain() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(0L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(8L, 30L))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusHours(25), false)));

        quizService.submit(user, 5L, 30L, answers(6));

        verify(quizAttemptRepository).save(any());
    }

    @Test
    void failedQuizDoesNotExposeCorrectAnswersButPassedQuizDoes() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(1L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(8L, 30L))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusMinutes(1), false)));

        QuizView failed = quizService.buildQuiz(item, enrollment);
        assertTrue(failed.getCorrectAnswers().isEmpty());
        assertFalse(failed.isPassed());
        assertFalse(failed.isCanAttempt());
        assertEquals(2, failed.getAttemptsRemaining());
        assertTrue(failed.getMinutesUntilNextAttempt() > 0);

        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(8L, 30L))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusMinutes(11), true)));
        when(quizAttemptRepository.existsByEnrollmentIdAndModuleItemIdAndPassedTrue(8L, 30L)).thenReturn(true);
        QuizView passed = quizService.buildQuiz(item, enrollment);
        assertTrue(passed.isPassed());
        assertEquals(10, passed.getCorrectAnswers().size());
        assertEquals("Вариант 11", passed.getCorrectAnswers().get(0).getCorrectOptionText());
        assertFalse(passed.isCanAttempt());
    }

    @Test
    void retakeAfterPassIsRejectedBeforeSaving() {
        when(quizAttemptRepository.existsByEnrollmentIdAndModuleItemIdAndPassedTrue(8L, 30L)).thenReturn(true);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> quizService.submit(user, 5L, 30L, answers(10)));
        assertEquals("quiz.error.alreadyPassed", error.getMessage());

        verify(quizAttemptRepository, never()).save(any());
        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    void limitsAreScopedToIndividualQuizItems() {
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(30L), any(LocalDateTime.class))).thenReturn(3L);
        when(quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                eq(8L), eq(31L), any(LocalDateTime.class))).thenReturn(0L);
        when(quizAttemptRepository.findFirstByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
                eq(8L), eq(30L), any(LocalDateTime.class)))
                .thenReturn(Optional.of(existingAttempt(LocalDateTime.now().minusHours(23), false)));
        ModuleItem otherQuiz = ModuleItem.builder().itemType(ModuleItem.ItemType.CONTROL).build();
        otherQuiz.setId(31L);

        QuizView blocked = quizService.buildQuiz(item, enrollment);
        QuizView available = quizService.buildQuiz(otherQuiz, enrollment);

        assertTrue(blocked.isDailyLimitReached());
        assertFalse(blocked.isCanAttempt());
        assertTrue(available.isCanAttempt());
        assertEquals(3, available.getAttemptsRemaining());
    }

    private QuizAttempt existingAttempt(LocalDateTime createdAt, boolean passed) {
        QuizAttempt attempt = QuizAttempt.builder()
                .enrollment(enrollment)
                .moduleItem(item)
                .correctCount(passed ? 8 : 5)
                .totalCount(10)
                .scorePercent(passed ? 80 : 50)
                .passed(passed)
                .build();
        attempt.setCreatedAt(createdAt);
        return attempt;
    }

    private Map<Long, Long> answers(int correct) {
        Map<Long, Long> answers = new HashMap<>();
        for (long id = 1; id <= QUESTION_COUNT; id++) {
            answers.put(id, id <= correct ? correctOptionId(id) : correctOptionId(id) + 1);
        }
        return answers;
    }

    private long correctOptionId(long questionId) {
        return questionId * 10 + 1;
    }

    private QuizQuestion question(long id) {
        QuizQuestion question = QuizQuestion.builder()
                .moduleItem(item)
                .text("Вопрос " + id)
                .orderIndex((int) id)
                .build();
        question.setId(id);
        question.getOptions().add(option(question, correctOptionId(id), true));
        question.getOptions().add(option(question, correctOptionId(id) + 1, false));
        return question;
    }

    private QuizOption option(QuizQuestion question, long id, boolean correct) {
        QuizOption option = QuizOption.builder()
                .question(question)
                .text("Вариант " + id)
                .isCorrect(correct)
                .build();
        option.setId(id);
        return option;
    }
}

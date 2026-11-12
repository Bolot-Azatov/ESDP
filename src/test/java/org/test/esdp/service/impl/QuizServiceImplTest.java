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
import static org.mockito.Mockito.never;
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

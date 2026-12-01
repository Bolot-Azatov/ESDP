package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.ProgressSummary;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.QuizAttemptRepository;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.RitualService;
import org.test.esdp.service.StateService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProgressSummaryServiceImplTest {

    @Mock
    private AccessService accessService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private CourseService courseService;
    @Mock
    private ProgressService progressService;
    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;
    @Mock
    private QuizAttemptRepository quizAttemptRepository;
    @Mock
    private RitualService ritualService;
    @Mock
    private StateService stateService;
    @Mock
    private StateAssessmentRepository stateAssessmentRepository;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private ProgressSummaryServiceImpl progressSummaryService;

    private User user;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        enrollment = new Enrollment();
        enrollment.setId(8L);
        enrollment.setUser(user);

        Course course = new Course();
        course.setId(5L);
        Module module = new Module();
        module.setCourse(course);

        List<ModuleItem> items = List.of(
                item(51L, ModuleItem.ItemType.THEORY),
                item(52L, ModuleItem.ItemType.PRACTICE),
                item(53L, ModuleItem.ItemType.PRACTICE),
                item(54L, ModuleItem.ItemType.PRACTICE),
                item(55L, ModuleItem.ItemType.CONTROL),
                item(56L, ModuleItem.ItemType.CONTROL)
        );

        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));
        when(courseService.getStructure(5L)).thenReturn(new CourseStructure(course, List.of(new ModuleView(module, items, 1))));
        when(ritualService.getWeekSummary(user)).thenReturn(List.of());
        when(stateAssessmentRepository.findFirstByUserIdOrderByAssessmentDateAsc(1L)).thenReturn(Optional.empty());
        when(stateService.getAverageScore(any(), any(), any())).thenReturn(null);
    }

    @Test
    void practicePercentCountsApprovedPracticesOfThisCourse() {
        when(practiceSubmissionRepository.findItemIdsByStatus(8L, PracticeSubmission.ReviewStatus.APPROVED))
                .thenReturn(List.of(52L, 54L, 99L));

        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertEquals(2, summary.getPracticeApproved());
        assertEquals(3, summary.getPracticeTotal());
        assertEquals(66, summary.getPracticePercent());
    }

    @Test
    void quizPercentIsAverageOfBestResultsOfThisCourse() {
        when(quizAttemptRepository.findBestPercentByItem(8L)).thenReturn(List.of(
                new Object[]{55L, 80},
                new Object[]{56L, 65},
                new Object[]{99L, 10}
        ));

        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertEquals(73, summary.getQuizPercent());
        assertEquals(2, summary.getQuizTaken());
        assertEquals(2, summary.getQuizTotal());
    }

    @Test
    void metricsWithoutDataStayEmpty() {
        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertEquals(0, summary.getPracticePercent());
        assertNull(summary.getQuizPercent());
        assertNull(summary.getRitualPercent());
        assertNull(summary.getStateCurrent());
        assertNull(summary.getStateFirst());
    }

    private ModuleItem item(Long id, ModuleItem.ItemType type) {
        ModuleItem item = ModuleItem.builder()
                .title("Элемент " + id)
                .itemType(type)
                .orderIndex(id.intValue())
                .build();
        item.setId(id);
        return item;
    }

    @Test
    void modulesShowCompletedItemsOfEachModule() {
        when(progressService.getCompletedItemIds(8L)).thenReturn(Set.of(51L, 52L));

        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertEquals(1, summary.getModules().size());
        assertEquals(2, summary.getModules().get(0).getCompletedItems());
        assertEquals(6, summary.getModules().get(0).getTotalItems());
        assertFalse(summary.getModules().get(0).isCompleted());
    }

    @Test
    void moduleIsCompletedWhenAllItemsAreDone() {
        when(progressService.getCompletedItemIds(8L)).thenReturn(Set.of(51L, 52L, 53L, 54L, 55L, 56L));

        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertTrue(summary.getModules().get(0).isCompleted());
    }

    @Test
    void stateWeeksAreEmptyWithoutAssessments() {
        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertTrue(summary.getStateWeeks().isEmpty());
    }

    @Test
    void stateWeeksHaveEightWeeksWhenThereIsAScore() {
        LocalDate today = LocalDate.now(clock);
        when(stateService.getAverageScore(any(), eq(today.minusDays(6)), eq(today))).thenReturn(7.5);

        ProgressSummary summary = progressSummaryService.build(user, 5L);

        assertEquals(8, summary.getStateWeeks().size());
        assertEquals(7.5, summary.getStateWeeks().get(7).getAverage());
        assertNull(summary.getStateWeeks().get(0).getAverage());
    }
}
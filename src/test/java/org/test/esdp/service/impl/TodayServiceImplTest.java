package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.support.MessageSourceAccessor;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.TodayTaskView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.NeuroRitualLog;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroRitualLogRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.StateAssessmentRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TodayServiceImplTest {

    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;
    @Mock
    private ProgressService progressService;
    @Mock
    private NeuroRitualRepository neuroRitualRepository;
    @Mock
    private NeuroRitualLogRepository neuroRitualLogRepository;
    @Mock
    private StateAssessmentRepository stateAssessmentRepository;
    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;
    @Mock
    private MessageSourceAccessor messages;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private TodayServiceImpl todayService;

    @Test
    void noActiveEnrollmentsGivesEmptyList() {
        User user = user(1L);
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of());

        assertTrue(todayService.getTasks(user).isEmpty());
    }

    @Test
    void firstTaskIsFirstNotCompletedLessonOfMainCourse() {
        User user = user(1L);
        Enrollment main = enrollment(7L, user, course(5L));
        Enrollment other = enrollment(8L, user, course(6L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(main, other));
        when(courseService.getStructure(5L)).thenReturn(structure(
                item(20L, ModuleItem.ItemType.THEORY),
                item(21L, ModuleItem.ItemType.THEORY),
                item(22L, ModuleItem.ItemType.THEORY)));
        when(courseService.getStructure(6L)).thenReturn(structure(item(30L, ModuleItem.ItemType.THEORY)));
        when(progressService.getCompletedItemIds(7L)).thenReturn(Set.of(20L));
        stateDone(user, LocalDate.now(clock));

        List<TodayTaskView> tasks = todayService.getTasks(user);

        assertEquals("/learn/5/lessons/21", tasks.get(0).getUrl());
        assertFalse(urls(tasks).contains("/learn/6/lessons/30"));
    }

    @Test
    void ritualWithoutMarkTodayIsInList() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        mockCourseWithRitual(user);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 40L, today)).thenReturn(Optional.empty());
        stateDone(user, today);

        List<String> urls = urls(todayService.getTasks(user));

        assertTrue(urls.contains("/learn/5/lessons/25"));
    }

    @Test
    void ritualMarkedTodayIsShownAsDone() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        mockCourseWithRitual(user);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 40L, today))
                .thenReturn(Optional.of(new NeuroRitualLog()));
        stateDone(user, today);

        TodayTaskView task = findByUrl(todayService.getTasks(user), "/learn/5/lessons/25");

        assertTrue(task.isCompleted());
    }

    @Test
    void ritualWithoutMarkTodayIsNotDone() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        mockCourseWithRitual(user);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 40L, today)).thenReturn(Optional.empty());
        stateDone(user, today);

        TodayTaskView task = findByUrl(todayService.getTasks(user), "/learn/5/lessons/25");

        assertFalse(task.isCompleted());
    }

    @Test
    void noStateAssessmentTodayGivesStateTask() {
        User user = user(1L);
        mockSimpleCourse(user);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, LocalDate.now(clock))).thenReturn(Optional.empty());

        assertTrue(urls(todayService.getTasks(user)).contains("/cabinet/state"));
    }

    @Test
    void stateAssessmentDoneTodayIsShownAsDone() {
        User user = user(1L);
        mockSimpleCourse(user);
        stateDone(user, LocalDate.now(clock));

        TodayTaskView task = findByUrl(todayService.getTasks(user), "/cabinet/state");

        assertTrue(task.isCompleted());
    }

    @Test
    void stateTaskWithoutAssessmentIsNotDone() {
        User user = user(1L);
        mockSimpleCourse(user);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, LocalDate.now(clock))).thenReturn(Optional.empty());

        TodayTaskView task = findByUrl(todayService.getTasks(user), "/cabinet/state");

        assertFalse(task.isCompleted());
    }

    @Test
    void allTaskTypesAreInListTogether() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        Enrollment main = enrollment(7L, user, course(5L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(main));
        when(courseService.getStructure(5L)).thenReturn(structure(
                item(20L, ModuleItem.ItemType.THEORY),
                item(25L, ModuleItem.ItemType.NEURO_RITUAL)));
        when(progressService.getCompletedItemIds(7L)).thenReturn(Set.of());
        NeuroRitual ritual = NeuroRitual.builder().title("Дыхание").build();
        ritual.setId(40L);
        when(neuroRitualRepository.findByModuleItemId(25L)).thenReturn(Optional.of(ritual));
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 40L, today)).thenReturn(Optional.empty());
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, today)).thenReturn(Optional.empty());
        ModuleItem practice = item(50L, ModuleItem.ItemType.PRACTICE);
        when(practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(
                submission(practice, PracticeSubmission.ReviewStatus.REVISION_NEEDED)));

        List<String> urls = urls(todayService.getTasks(user));

        assertEquals(4, urls.size());
        assertTrue(urls.contains("/learn/5/lessons/20"));
        assertTrue(urls.contains("/learn/5/lessons/25"));
        assertTrue(urls.contains("/cabinet/state"));
        assertTrue(urls.contains("/learn/5/lessons/50"));
    }

    @Test
    void practiceIsInListWhenLastSubmissionNeedsRevision() {
        User user = user(1L);
        mockSimpleCourse(user);
        stateDone(user, LocalDate.now(clock));
        ModuleItem practice = item(50L, ModuleItem.ItemType.PRACTICE);
        when(practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(
                submission(practice, PracticeSubmission.ReviewStatus.REVISION_NEEDED),
                submission(practice, PracticeSubmission.ReviewStatus.SUBMITTED)));

        assertTrue(urls(todayService.getTasks(user)).contains("/learn/5/lessons/50"));
    }

    @Test
    void practiceIsNotInListWhenLastSubmissionIsNotRevision() {
        User user = user(1L);
        mockSimpleCourse(user);
        stateDone(user, LocalDate.now(clock));
        ModuleItem practice = item(50L, ModuleItem.ItemType.PRACTICE);
        when(practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(
                submission(practice, PracticeSubmission.ReviewStatus.APPROVED),
                submission(practice, PracticeSubmission.ReviewStatus.REVISION_NEEDED)));

        assertFalse(urls(todayService.getTasks(user)).contains("/learn/5/lessons/50"));
    }

    @Test
    void tuesdayTwoAmInBishkekQueriesTuesdayDate() {
        Clock bishkekTwoAm = Clock.fixed(
                Instant.parse("2026-11-30T20:00:00Z"),
                ZoneId.of("Asia/Bishkek")
        );
        TodayServiceImpl bishkekService = new TodayServiceImpl(
                accessService, courseService, progressService,
                neuroRitualRepository, neuroRitualLogRepository,
                stateAssessmentRepository, practiceSubmissionRepository,
                messages, bishkekTwoAm
        );

        User user = user(1L);
        mockCourseWithRitual(user);
        LocalDate tuesdayInBishkek = LocalDate.of(2026, 12, 1);

        bishkekService.getTasks(user);

        verify(neuroRitualLogRepository).findByUserIdAndRitualIdAndLogDate(1L, 40L, tuesdayInBishkek);
        verify(stateAssessmentRepository).findByUserIdAndAssessmentDate(1L, tuesdayInBishkek);
    }

    private void mockSimpleCourse(User user) {
        Enrollment main = enrollment(7L, user, course(5L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(main));
        when(courseService.getStructure(5L)).thenReturn(structure(item(20L, ModuleItem.ItemType.THEORY)));
        when(progressService.getCompletedItemIds(7L)).thenReturn(Set.of(20L));
    }

    private void mockCourseWithRitual(User user) {
        Enrollment main = enrollment(7L, user, course(5L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(main));
        when(courseService.getStructure(5L)).thenReturn(structure(
                item(20L, ModuleItem.ItemType.THEORY),
                item(25L, ModuleItem.ItemType.NEURO_RITUAL)));
        when(progressService.getCompletedItemIds(7L)).thenReturn(Set.of(20L, 25L));
        NeuroRitual ritual = NeuroRitual.builder().title("Дыхание").build();
        ritual.setId(40L);
        when(neuroRitualRepository.findByModuleItemId(25L)).thenReturn(Optional.of(ritual));
    }

    private void stateDone(User user, LocalDate date) {
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(user.getId(), date))
                .thenReturn(Optional.of(new StateAssessment()));
    }

    private TodayTaskView findByUrl(List<TodayTaskView> tasks, String url) {
        for (TodayTaskView task : tasks) {
            if (task.getUrl().equals(url)) {
                return task;
            }
        }
        return null;
    }

    private List<String> urls(List<TodayTaskView> tasks) {
        List<String> urls = new ArrayList<>();
        for (TodayTaskView task : tasks) {
            urls.add(task.getUrl());
        }
        return urls;
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private Course course(Long id) {
        Course course = Course.builder().title("Курс " + id).build();
        course.setId(id);
        return course;
    }

    private Enrollment enrollment(Long id, User user, Course course) {
        Enrollment enrollment = Enrollment.builder().user(user).course(course).build();
        enrollment.setId(id);
        return enrollment;
    }

    private ModuleItem item(Long id, ModuleItem.ItemType type) {
        ModuleItem item = ModuleItem.builder().itemType(type).title("Урок " + id).build();
        item.setId(id);
        return item;
    }

    private CourseStructure structure(ModuleItem... items) {
        return new CourseStructure(null, List.of(new ModuleView(null, List.of(items), 1)));
    }

    private PracticeSubmission submission(ModuleItem item, PracticeSubmission.ReviewStatus status) {
        PracticeSubmission submission = new PracticeSubmission();
        submission.setModuleItem(item);
        submission.setStatus(status);
        return submission;
    }
}
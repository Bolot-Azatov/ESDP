package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.RitualDayView;
import org.test.esdp.dto.RitualWeekView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.NeuroRitualLog;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroRitualLogRepository;
import org.test.esdp.repository.NeuroRitualRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RitualServiceImplTest {

    @Mock
    private NeuroRitualRepository neuroRitualRepository;
    @Mock
    private NeuroRitualLogRepository neuroRitualLogRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private RitualServiceImpl ritualService;

    @Test
    void markDoneSavesLogForToday() {
        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 7);
        LocalDate today = LocalDate.now(clock);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, today)).thenReturn(Optional.empty());
        when(neuroRitualRepository.findById(10L)).thenReturn(Optional.of(ritual));

        ritualService.markDone(user, 10L);

        ArgumentCaptor<NeuroRitualLog> captor = ArgumentCaptor.forClass(NeuroRitualLog.class);
        verify(neuroRitualLogRepository).saveAndFlush(captor.capture());
        NeuroRitualLog saved = captor.getValue();
        assertEquals(today, saved.getLogDate());
        assertTrue(saved.getIsCompleted());
        assertEquals(user, saved.getUser());
        assertEquals(ritual, saved.getRitual());
    }

    @Test
    void tuesdayTwoAmInBishkekLogsOnTuesdayAndTodayIsNotFuture() {
        Clock bishkekTwoAm = Clock.fixed(
                Instant.parse("2026-11-30T20:00:00Z"),
                ZoneId.of("Asia/Bishkek")
        );
        RitualServiceImpl bishkekService = new RitualServiceImpl(
                neuroRitualRepository, neuroRitualLogRepository, accessService, courseService, bishkekTwoAm
        );

        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 7);
        LocalDate bishkekTuesday = LocalDate.of(2026, 12, 1);

        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, bishkekTuesday))
                .thenReturn(Optional.empty());
        when(neuroRitualRepository.findById(10L)).thenReturn(Optional.of(ritual));

        bishkekService.markDone(user, 10L);

        ArgumentCaptor<NeuroRitualLog> captor = ArgumentCaptor.forClass(NeuroRitualLog.class);
        verify(neuroRitualLogRepository).saveAndFlush(captor.capture());
        assertEquals(bishkekTuesday, captor.getValue().getLogDate());

        mockOneCourseWithRitual(user, 100L, 500L, ritual);
        List<RitualDayView> days = bishkekService.getWeekSummary(user).get(0).getDays();

        assertEquals(LocalDate.of(2026, 11, 30), days.get(0).getDate());
        assertEquals(bishkekTuesday, days.get(1).getDate());
        assertTrue(days.get(1).isToday());
        assertFalse(days.get(1).isFuture());
        assertTrue(days.get(2).isFuture());
    }

    @Test
    void markDoneTwiceADayDoesNotSaveSecondLog() {
        LocalDate today = LocalDate.now(clock);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, today))
                .thenReturn(Optional.of(log(ritual(10L, 7), today, true)));

        ritualService.markDone(user(1L), 10L);

        verify(neuroRitualLogRepository, never()).saveAndFlush(any());
        verifyNoInteractions(neuroRitualRepository);
    }

    @Test
    void markDoneParallelSecondClickDoesNotFail() {
        LocalDate today = LocalDate.now(clock);
        NeuroRitual ritual = ritual(10L, 7);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, today))
                .thenReturn(Optional.empty(), Optional.of(log(ritual, today, true)));
        when(neuroRitualRepository.findById(10L)).thenReturn(Optional.of(ritual));
        when(neuroRitualLogRepository.saveAndFlush(any(NeuroRitualLog.class)))
                .thenThrow(new DataIntegrityViolationException("uq_neuro_ritual_logs_user_ritual_date"));

        ritualService.markDone(user(1L), 10L);

        verify(neuroRitualLogRepository, times(2)).findByUserIdAndRitualIdAndLogDate(1L, 10L, today);
    }

    @Test
    void markDoneUnknownRitualReturns404() {
        LocalDate today = LocalDate.now(clock);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 99L, today)).thenReturn(Optional.empty());
        when(neuroRitualRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ritualService.markDone(user(1L), 99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(neuroRitualLogRepository, never()).saveAndFlush(any());
    }

    @Test
    void markDoneWithNullUserOrRitualDoesNothing() {
        ritualService.markDone(null, 10L);
        ritualService.markDone(user(1L), null);

        verifyNoInteractions(neuroRitualLogRepository, neuroRitualRepository);
    }

    @Test
    void isDoneTodayTrueWhenLogForTodayExists() {
        LocalDate today = LocalDate.now(clock);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, today))
                .thenReturn(Optional.of(log(ritual(10L, 7), today, true)));

        assertTrue(ritualService.isDoneToday(user(1L), 10L));
    }

    @Test
    void isDoneTodayFalseWhenNoLogForToday() {
        LocalDate today = LocalDate.now(clock);
        when(neuroRitualLogRepository.findByUserIdAndRitualIdAndLogDate(1L, 10L, today)).thenReturn(Optional.empty());

        assertFalse(ritualService.isDoneToday(user(1L), 10L));
    }

    @Test
    void weekSummaryHasSevenDaysStartingFromMonday() {
        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 5);
        mockOneCourseWithRitual(user, 100L, 500L, ritual);

        List<RitualWeekView> summary = ritualService.getWeekSummary(user);

        assertEquals(1, summary.size());
        List<RitualDayView> days = summary.get(0).getDays();
        assertEquals(7, days.size());

        LocalDate today = LocalDate.now(clock);
        LocalDate expectedMonday = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate expectedSunday = expectedMonday.plusDays(6);

        assertEquals(expectedMonday, days.get(0).getDate());
        assertEquals(expectedSunday, days.get(6).getDate());
        assertEquals(today.equals(expectedSunday), days.get(6).isToday());
        assertEquals(5, summary.get(0).getTargetFrequency());
    }

    @Test
    void weekSummaryCountsOnlyCompletedLogs() {
        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 7);
        LocalDate today = LocalDate.now(clock);
        LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        int todayIndex = today.getDayOfWeek().getValue() - 1;
        int otherCompletedIndex = (todayIndex + 1) % 7;
        int notCompletedIndex = (todayIndex + 2) % 7;

        mockOneCourseWithRitual(user, 100L, 500L, ritual);
        when(neuroRitualLogRepository.findByUserIdAndLogDateBetween(1L, startOfWeek, endOfWeek)).thenReturn(List.of(
                log(ritual, today, true),
                log(ritual, startOfWeek.plusDays(notCompletedIndex), false),
                log(ritual, startOfWeek.plusDays(otherCompletedIndex), true)
        ));

        RitualWeekView view = ritualService.getWeekSummary(user).get(0);

        assertEquals(2, view.getCompletedCount());
        assertTrue(view.isDoneToday());
        assertFalse(view.getDays().get(notCompletedIndex).isCompleted());
        assertTrue(view.getDays().get(otherCompletedIndex).isCompleted());
    }

    @Test
    void weekSummaryNotDoneTodayWhenTodayLogIsNotCompleted() {
        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 7);
        LocalDate today = LocalDate.now(clock);
        LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        mockOneCourseWithRitual(user, 100L, 500L, ritual);
        when(neuroRitualLogRepository.findByUserIdAndLogDateBetween(1L, startOfWeek, endOfWeek))
                .thenReturn(List.of(log(ritual, today, false)));

        RitualWeekView view = ritualService.getWeekSummary(user).get(0);

        assertFalse(view.isDoneToday());
        assertEquals(0, view.getCompletedCount());
    }

    @Test
    void weekSummaryShowsRitualFromTwoCoursesOnce() {
        User user = user(1L);
        ModuleItem shared = ritualItem(500L);
        NeuroRitual ritual = ritual(10L, 7);
        ritual.setModuleItem(shared);
        Enrollment first = enrollment(user, course(100L));
        Enrollment second = enrollment(user, course(200L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(first, second));
        when(courseService.getStructure(100L)).thenReturn(structure(first.getCourse(), shared));
        when(courseService.getStructure(200L)).thenReturn(structure(second.getCourse(), shared));
        when(neuroRitualRepository.findByModuleItemIdIn(List.of(500L, 500L))).thenReturn(List.of(ritual));

        List<RitualWeekView> summary = ritualService.getWeekSummary(user);

        assertEquals(1, summary.size());
        assertEquals(100L, summary.get(0).getCourseId());
    }

    // SCRUM-614: число запросов не зависит от количества ритуалов
    @Test
    void weekSummaryLoadsRitualsAndLogsOnceForAllRituals() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        LocalDate startOfWeek = today.with(java.time.DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        Enrollment first = enrollment(user, course(100L));
        Enrollment second = enrollment(user, course(200L));
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(first, second));

        List<ModuleItem> firstItems = new java.util.ArrayList<>();
        List<ModuleItem> secondItems = new java.util.ArrayList<>();
        List<NeuroRitual> rituals = new java.util.ArrayList<>();
        for (long i = 0; i < 12; i++) {
            ModuleItem item = ritualItem(500L + i);
            (i < 8 ? firstItems : secondItems).add(item);
            NeuroRitual ritual = ritual(10L + i, 5);
            ritual.setModuleItem(item);
            rituals.add(ritual);
        }
        when(courseService.getStructure(100L)).thenReturn(new CourseStructure(first.getCourse(), List.of(new ModuleView(null, firstItems, 1))));
        when(courseService.getStructure(200L)).thenReturn(new CourseStructure(second.getCourse(), List.of(new ModuleView(null, secondItems, 1))));
        when(neuroRitualRepository.findByModuleItemIdIn(any())).thenReturn(rituals);
        when(neuroRitualLogRepository.findByUserIdAndLogDateBetween(1L, startOfWeek, endOfWeek)).thenReturn(List.of(
                log(rituals.get(0), startOfWeek, true),
                log(rituals.get(0), today, true),
                log(rituals.get(9), today, true),
                log(rituals.get(9), startOfWeek, false)));

        List<RitualWeekView> summary = ritualService.getWeekSummary(user);

        verify(neuroRitualRepository, times(1)).findByModuleItemIdIn(any());
        verify(neuroRitualRepository, never()).findByModuleItemId(any());
        verify(neuroRitualLogRepository, times(1)).findByUserIdAndLogDateBetween(1L, startOfWeek, endOfWeek);
        assertEquals(12, summary.size());
        assertEquals(today.equals(startOfWeek) ? 1 : 2, summary.get(0).getCompletedCount());
        assertTrue(summary.get(0).isDoneToday());
        assertEquals(200L, summary.get(9).getCourseId());
        assertEquals(1, summary.get(9).getCompletedCount());
        assertTrue(summary.get(9).isDoneToday());
        assertFalse(summary.get(5).isDoneToday());
        assertEquals(0, summary.get(5).getCompletedCount());
    }

    @Test
    void weekSummaryDefaultTargetIsSevenTimesAWeek() {
        User user = user(1L);
        NeuroRitual ritual = ritual(10L, 7);
        ritual.setTargetFrequencyPerWeek(null);
        mockOneCourseWithRitual(user, 100L, 500L, ritual);

        RitualWeekView view = ritualService.getWeekSummary(user).get(0);

        assertEquals(7, view.getTargetFrequency());
    }

    @Test
    void weekSummaryEmptyWithoutActiveEnrollments() {
        User user = user(1L);
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of());

        List<RitualWeekView> summary = ritualService.getWeekSummary(user);

        assertTrue(summary.isEmpty());
        verifyNoInteractions(neuroRitualLogRepository, courseService);
    }

    private void mockOneCourseWithRitual(User user, Long courseId, Long itemId, NeuroRitual ritual) {
        Enrollment enrollment = enrollment(user, course(courseId));
        ModuleItem item = ritualItem(itemId);
        ritual.setModuleItem(item);
        when(accessService.getActiveEnrollments(user)).thenReturn(List.of(enrollment));
        when(courseService.getStructure(courseId)).thenReturn(structure(enrollment.getCourse(), item));
        when(neuroRitualRepository.findByModuleItemIdIn(List.of(itemId))).thenReturn(List.of(ritual));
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

    private Enrollment enrollment(User user, Course course) {
        return Enrollment.builder().user(user).course(course).build();
    }

    private ModuleItem ritualItem(Long id) {
        ModuleItem item = ModuleItem.builder().itemType(ModuleItem.ItemType.NEURO_RITUAL).build();
        item.setId(id);
        return item;
    }

    private CourseStructure structure(Course course, ModuleItem item) {
        return new CourseStructure(course, List.of(new ModuleView(null, List.of(item), 1)));
    }

    private NeuroRitual ritual(Long id, Integer target) {
        NeuroRitual ritual = NeuroRitual.builder().title("Дыхание").targetFrequencyPerWeek(target).build();
        ritual.setId(id);
        return ritual;
    }

    private NeuroRitualLog log(NeuroRitual ritual, LocalDate date, boolean completed) {
        return NeuroRitualLog.builder().ritual(ritual).logDate(date).isCompleted(completed).build();
    }
}
package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.test.esdp.dto.StateComparisonView;
import org.test.esdp.dto.StateForm;
import org.test.esdp.dto.StatePeriodAverage;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.User;
import org.test.esdp.repository.StateAssessmentRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StateServiceImplTest {

    @Mock
    private StateAssessmentRepository stateAssessmentRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private StateServiceImpl stateService;

    @Test
    void saveTodayCreatesNewAssessment() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, today)).thenReturn(Optional.empty());

        stateService.saveToday(user, form(8, 6, 4, 7, "  хорошо спал  "));

        StateAssessment saved = captureSaved();
        assertEquals(user, saved.getUser());
        assertEquals(today, saved.getAssessmentDate());
        assertEquals(8, saved.getEnergyLevel());
        assertEquals(6, saved.getMentalClarity());
        assertEquals(4, saved.getStressLevel());
        assertEquals(7, saved.getSleepQuality());
        assertEquals("хорошо спал", saved.getNotes());
    }

    @Test
    void saveTodayAtOneAmBishkekUsesNewDayDateAndDoesNotOverwriteYesterday() {
        Clock bishkekOneAm = Clock.fixed(
                Instant.parse("2026-11-30T19:00:00Z"),
                ZoneId.of("Asia/Bishkek")
        );
        StateServiceImpl bishkekService = new StateServiceImpl(stateAssessmentRepository, bishkekOneAm);
        User user = user(1L);
        LocalDate bishkekToday = LocalDate.of(2026, 12, 1);

        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, bishkekToday)).thenReturn(Optional.empty());

        bishkekService.saveToday(user, form(8, 7, 3, 8, "ночь"));

        verify(stateAssessmentRepository).findByUserIdAndAssessmentDate(1L, bishkekToday);
        verify(stateAssessmentRepository, never()).findByUserIdAndAssessmentDate(1L, LocalDate.of(2026, 11, 30));
        assertEquals(bishkekToday, captureSaved().getAssessmentDate());
    }

    @Test
    void saveTodaySecondTimeUpdatesSameRecord() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        StateAssessment existing = assessment(today, 5, 5, 5, 5);
        existing.setId(50L);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, today)).thenReturn(Optional.of(existing));

        stateService.saveToday(user, form(9, 8, 2, 7, null));

        StateAssessment saved = captureSaved();
        assertSame(existing, saved);
        assertEquals(50L, saved.getId());
        assertEquals(9, saved.getEnergyLevel());
        assertEquals(2, saved.getStressLevel());
    }

    @Test
    void saveTodayBlankNotesBecomeNull() {
        LocalDate today = LocalDate.now(clock);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, today)).thenReturn(Optional.empty());

        stateService.saveToday(user(1L), form(5, 5, 5, 5, "   "));

        assertNull(captureSaved().getNotes());
    }

    @Test
    void saveTodayParallelSecondSaveUpdatesRecordFromFirst() {
        User user = user(1L);
        LocalDate today = LocalDate.now(clock);
        StateAssessment fromFirst = assessment(today, 5, 5, 5, 5);
        fromFirst.setId(70L);
        when(stateAssessmentRepository.findByUserIdAndAssessmentDate(1L, today))
                .thenReturn(Optional.empty(), Optional.of(fromFirst));
        when(stateAssessmentRepository.saveAndFlush(any(StateAssessment.class)))
                .thenThrow(new DataIntegrityViolationException("uq_state_assessments_user_date"));

        stateService.saveToday(user, form(9, 8, 2, 7, "второй"));

        verify(stateAssessmentRepository).save(fromFirst);
        assertEquals(70L, fromFirst.getId());
        assertEquals(9, fromFirst.getEnergyLevel());
        assertEquals(2, fromFirst.getStressLevel());
        assertEquals("второй", fromFirst.getNotes());
    }

    @Test
    void saveTodayWithNullUserOrFormDoesNothing() {
        stateService.saveToday(null, form(5, 5, 5, 5, null));
        stateService.saveToday(user(1L), null);

        verify(stateAssessmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void overallScoreFormulaFirstSet() {
        LocalDate today = LocalDate.now(clock);
        mockPeriod(today.minusDays(6), today, List.of(assessment(today, 8, 6, 4, 7)));

        Double score = stateService.getAverageScore(user(1L), today.minusDays(6), today);

        assertEquals(7.0, score);
    }

    @Test
    void overallScoreFormulaSecondSetWithRounding() {
        LocalDate today = LocalDate.now(clock);
        mockPeriod(today.minusDays(6), today, List.of(assessment(today, 7, 8, 3, 6)));

        Double score = stateService.getAverageScore(user(1L), today.minusDays(6), today);

        assertEquals(7.3, score);
    }

    @Test
    void averageScoreForEmptyPeriodIsNull() {
        LocalDate today = LocalDate.now(clock);
        mockPeriod(today.minusDays(6), today, List.of());

        assertNull(stateService.getAverageScore(user(1L), today.minusDays(6), today));
    }

    @Test
    void weekComparisonUsesLastSevenAndPreviousSevenDays() {
        LocalDate today = LocalDate.now(clock);
        mockPeriod(today.minusDays(6), today, List.of(
                assessment(today, 8, 6, 4, 7),
                assessment(today.minusDays(2), 6, 8, 2, 9)
        ));
        mockPeriod(today.minusDays(13), today.minusDays(7), List.of(assessment(today.minusDays(10), 5, 5, 5, 5)));

        StateComparisonView view = stateService.getWeekComparison(user(1L));

        StatePeriodAverage current = view.getCurrentWeek();
        assertEquals(7.0, current.getEnergy());
        assertEquals(7.0, current.getClarity());
        assertEquals(3.0, current.getStress());
        assertEquals(8.0, current.getSleep());
        assertEquals(7.5, current.getOverall());
        assertEquals(2, current.getDaysCount());

        StatePeriodAverage previous = view.getPreviousWeek();
        assertEquals(5.3, previous.getOverall());
        assertEquals(1, previous.getDaysCount());
    }

    @Test
    void weekComparisonWeekWithoutRecordsIsNull() {
        LocalDate today = LocalDate.now(clock);
        mockPeriod(today.minusDays(6), today, List.of(assessment(today, 8, 6, 4, 7)));
        mockPeriod(today.minusDays(13), today.minusDays(7), List.of());

        StateComparisonView view = stateService.getWeekComparison(user(1L));

        assertEquals(7.0, view.getCurrentWeek().getOverall());
        assertNull(view.getPreviousWeek());
    }

    @Test
    void historyPageAfterLastReturnsLastPage() {
        PageRequest tooFar = PageRequest.of(5, 10);
        PageRequest last = PageRequest.of(1, 10);
        Page<StateAssessment> empty = new PageImpl<>(List.of(), tooFar, 15);
        Page<StateAssessment> lastPage = new PageImpl<>(List.of(assessment(LocalDate.now(clock), 5, 5, 5, 5)), last, 15);
        when(stateAssessmentRepository.findByUserIdOrderByAssessmentDateDesc(1L, tooFar)).thenReturn(empty);
        when(stateAssessmentRepository.findByUserIdOrderByAssessmentDateDesc(1L, last)).thenReturn(lastPage);

        Page<StateAssessment> result = stateService.getHistory(user(1L), 5, 10);

        assertEquals(1, result.getNumber());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void historyNormalPageIsReturnedAsIs() {
        PageRequest first = PageRequest.of(0, 10);
        Page<StateAssessment> page = new PageImpl<>(List.of(assessment(LocalDate.now(clock), 5, 5, 5, 5)), first, 15);
        when(stateAssessmentRepository.findByUserIdOrderByAssessmentDateDesc(1L, first)).thenReturn(page);

        Page<StateAssessment> result = stateService.getHistory(user(1L), 0, 10);

        assertSame(page, result);
    }

    private void mockPeriod(LocalDate from, LocalDate to, List<StateAssessment> list) {
        when(stateAssessmentRepository.findByUserIdAndAssessmentDateBetween(1L, from, to)).thenReturn(list);
    }

    private StateAssessment captureSaved() {
        ArgumentCaptor<StateAssessment> captor = ArgumentCaptor.forClass(StateAssessment.class);
        verify(stateAssessmentRepository).saveAndFlush(captor.capture());
        return captor.getValue();
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private StateForm form(int energy, int clarity, int stress, int sleep, String notes) {
        StateForm form = new StateForm();
        form.setEnergyLevel(energy);
        form.setMentalClarity(clarity);
        form.setStressLevel(stress);
        form.setSleepQuality(sleep);
        form.setNotes(notes);
        return form;
    }

    private StateAssessment assessment(LocalDate date, int energy, int clarity, int stress, int sleep) {
        return StateAssessment.builder()
                .assessmentDate(date)
                .energyLevel(energy)
                .mentalClarity(clarity)
                .stressLevel(stress)
                .sleepQuality(sleep)
                .build();
    }
}
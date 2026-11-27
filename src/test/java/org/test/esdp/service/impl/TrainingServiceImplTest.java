package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;
import org.test.esdp.repository.NeuroTrainingLogRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class TrainingServiceImplTest {

    @Mock
    private NeuroTrainingLogRepository neuroTrainingLogRepository;
    @Mock
    private CourseService courseService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private ProgressService progressService;
    @Mock
    private AccessService accessService;

    @InjectMocks
    private TrainingServiceImpl trainingService;

    @Test
    void notTrainingItemReturns400() {
        when(courseService.getVisibleItem(5L, 20L)).thenReturn(item(20L, ModuleItem.ItemType.THEORY));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> trainingService.saveResult(user(1L), 5L, 20L, 3000, 0));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(neuroTrainingLogRepository, never()).save(any());
    }

    @Test
    void timeLessThan1000IsSavedAs1000() {
        mockTrainingItem();

        trainingService.saveResult(user(1L), 5L, 20L, 300, 0);

        assertEquals(1000, captureSaved().getReactionTimeMs());
    }

    @Test
    void negativeMistakesAreSavedAsZero() {
        mockTrainingItem();

        trainingService.saveResult(user(1L), 5L, 20L, 4000, -3);

        NeuroTrainingLog saved = captureSaved();
        assertEquals(4000, saved.getReactionTimeMs());
        assertEquals(100.0, saved.getAccuracyPercentage());
    }

    @Test
    void accuracyIsRoundedToOneDecimal() {
        mockTrainingItem();

        trainingService.saveResult(user(1L), 5L, 20L, 4000, 3);

        NeuroTrainingLog saved = captureSaved();
        assertEquals(89.3, saved.getAccuracyPercentage());
        assertEquals(25, saved.getScore());
    }

    @Test
    void accuracyWithFiveMistakes() {
        mockTrainingItem();

        trainingService.saveResult(user(1L), 5L, 20L, 4000, 5);

        assertEquals(83.3, captureSaved().getAccuracyPercentage());
    }

    @Test
    void enrolledStudentGetsItemCompleted() {
        ModuleItem item = mockTrainingItem();
        Enrollment enrollment = new Enrollment();
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        trainingService.saveResult(user(1L), 5L, 20L, 4000, 0);

        verify(progressService).completeItem(enrollment, item);
    }

    @Test
    void notEnrolledStudentDoesNotGetItemCompleted() {
        mockTrainingItem();
        when(enrollmentService.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        trainingService.saveResult(user(1L), 5L, 20L, 4000, 0);

        verify(progressService, never()).completeItem(any(), any());
    }

    @Test
    void lastAttemptsAreLimitedToLatestTrainerAndOrderedOldestFirst() {
        User student = user(12L);
        ModuleItem mostRecentTrainer = item(31L, ModuleItem.ItemType.NEURO_TRAINING);
        NeuroTrainingLog latest = attempt(mostRecentTrainer, 2200);
        NeuroTrainingLog middle = attempt(mostRecentTrainer, 3200);
        NeuroTrainingLog oldest = attempt(mostRecentTrainer, 4400);

        when(neuroTrainingLogRepository.findFirstByUserIdOrderByCreatedAtDesc(12L))
                .thenReturn(Optional.of(latest));
        when(neuroTrainingLogRepository.findByUserIdAndModuleItemIdOrderByCreatedAtDesc(
                12L, 31L, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(latest, middle, oldest)));

        List<NeuroTrainingLog> result = trainingService.getLastAttempts(student);

        assertEquals(List.of(oldest, middle, latest), result);
        verify(neuroTrainingLogRepository).findByUserIdAndModuleItemIdOrderByCreatedAtDesc(
                12L, 31L, PageRequest.of(0, 10));
    }

    @Test
    void lastAttemptsForUnknownUserAreEmpty() {
        assertEquals(List.of(), trainingService.getLastAttempts(null));
        verifyNoInteractions(neuroTrainingLogRepository);
    }

    @Test
    void lastAttemptsWhenHistoryIsEmptyAreEmpty() {
        when(neuroTrainingLogRepository.findFirstByUserIdOrderByCreatedAtDesc(12L))
                .thenReturn(Optional.empty());

        assertEquals(List.of(), trainingService.getLastAttempts(user(12L)));
    }

    @Test
    void invalidTimesAreNotDisplayedInTrend() {
        ModuleItem trainer = item(31L, ModuleItem.ItemType.NEURO_TRAINING);
        NeuroTrainingLog latest = attempt(trainer, 4000);
        NeuroTrainingLog invalid = attempt(trainer, null);
        when(neuroTrainingLogRepository.findFirstByUserIdOrderByCreatedAtDesc(12L))
                .thenReturn(Optional.of(latest));
        when(neuroTrainingLogRepository.findByUserIdAndModuleItemIdOrderByCreatedAtDesc(
                12L, 31L, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(latest, invalid)));

        assertEquals(List.of(latest), trainingService.getLastAttempts(user(12L)));
    }

    private NeuroTrainingLog attempt(ModuleItem trainer, Integer timeMs) {
        return NeuroTrainingLog.builder()
                .moduleItem(trainer)
                .reactionTimeMs(timeMs)
                .build();
    }

    private ModuleItem mockTrainingItem() {
        ModuleItem item = item(20L, ModuleItem.ItemType.NEURO_TRAINING);
        when(courseService.getVisibleItem(5L, 20L)).thenReturn(item);
        return item;
    }

    private NeuroTrainingLog captureSaved() {
        ArgumentCaptor<NeuroTrainingLog> captor = ArgumentCaptor.forClass(NeuroTrainingLog.class);
        verify(neuroTrainingLogRepository).save(captor.capture());
        return captor.getValue();
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private ModuleItem item(Long id, ModuleItem.ItemType type) {
        ModuleItem item = ModuleItem.builder().itemType(type).title("Тренажёр").build();
        item.setId(id);
        return item;
    }
}

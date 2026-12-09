package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ItemCompletion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.Certificate;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.CertificateService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressServiceImplTest {

    @Mock
    private ItemCompletionRepository itemCompletionRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CertificateService certificateService;

    @Mock
    private CertificateRepository certificateRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private ProgressServiceImpl progressService;

    private Enrollment enrollment;
    private ModuleItem item;

    @BeforeEach
    void init() {
        enrollment = new Enrollment();
        enrollment.setId(9L);

        item = new ModuleItem();
        item.setId(20L);
    }

    @Test
    void completingItemCallsCertificateIssuanceAfterSavingProgress() {
        when(enrollmentRepository.findByIdForUpdate(9L))
                .thenReturn(Optional.of(enrollment));

        when(itemCompletionRepository
                .findByEnrollmentIdAndModuleItemId(9L, 20L))
                .thenReturn(Optional.empty());

        when(itemCompletionRepository
                .saveAndFlush(any(ItemCompletion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        progressService.completeItem(enrollment, item);

        var order = inOrder(
                enrollmentRepository,
                itemCompletionRepository,
                certificateService
        );

        order.verify(enrollmentRepository)
                .findByIdForUpdate(9L);

        order.verify(itemCompletionRepository)
                .saveAndFlush(argThat(c -> LocalDateTime.now(clock).equals(c.getCompletedAt())));

        order.verify(certificateService)
                .issueIfCompleted(enrollment);
    }

    @Test
    void repeatedCompletionDoesNotSaveProgressAgainButChecksCertificate() {
        when(enrollmentRepository.findByIdForUpdate(9L))
                .thenReturn(Optional.of(enrollment));

        ItemCompletion completion = ItemCompletion.builder()
                .enrollment(enrollment)
                .moduleItem(item)
                .isCompleted(true)
                .build();

        when(itemCompletionRepository
                .findByEnrollmentIdAndModuleItemId(9L, 20L))
                .thenReturn(Optional.of(completion));

        progressService.completeItem(enrollment, item);
        progressService.completeItem(enrollment, item);

        verify(itemCompletionRepository, never())
                .saveAndFlush(any());

        verify(certificateService, times(2))
                .issueIfCompleted(enrollment);
    }

    @Test
    void countCompletedModulesCountsOnlyFullyCompletedModules() {
        ModuleItem first = moduleItem(31L);
        ModuleItem second = moduleItem(32L);
        ModuleItem third = moduleItem(33L);
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(first, second), 1),
                new ModuleView(null, List.of(third), 2)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of(
                completion(first), completion(second)));

        assertEquals(1, progressService.countCompletedModules(enrollment, structure));
    }

    @Test
    void countCompletedModulesSkipsEmptyModules() {
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(), 1)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of());

        assertEquals(0, progressService.countCompletedModules(enrollment, structure));
    }

    @Test
    void countCompletedModulesIgnoresOptionalItems() {
        ModuleItem mandatory = moduleItem(41L);
        ModuleItem optional = moduleItem(42L);
        optional.setIsMandatory(false);
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(mandatory, optional), 1)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of(
                completion(mandatory)));

        assertEquals(1, progressService.countCompletedModules(enrollment, structure));
    }

    @Test
    void optionalModuleIsNotDoneUntilCourseIsFinished() {
        ModuleItem mandatory = moduleItem(44L);
        ModuleItem optional = moduleItem(45L);
        optional.setIsMandatory(false);
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(mandatory), 1),
                new ModuleView(null, List.of(optional), 2)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of());

        assertEquals(0, progressService.countCompletedModules(enrollment, structure));
    }

    @Test
    void optionalModuleCountsWhenAllMandatoryItemsAreDone() {
        ModuleItem first = moduleItem(46L);
        ModuleItem second = moduleItem(47L);
        ModuleItem optional = moduleItem(48L);
        optional.setIsMandatory(false);
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(first), 1),
                new ModuleView(null, List.of(optional), 2),
                new ModuleView(null, List.of(second), 3)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of(
                completion(first), completion(second)));

        assertEquals(3, progressService.countCompletedModules(enrollment, structure));
        assertEquals(3, structure.moduleCount());
    }

    @Test
    void optionalModuleCountsWhenAllItsItemsAreDone() {
        ModuleItem mandatory = moduleItem(49L);
        ModuleItem optional = moduleItem(50L);
        optional.setIsMandatory(false);
        CourseStructure structure = new CourseStructure(null, List.of(
                new ModuleView(null, List.of(mandatory), 1),
                new ModuleView(null, List.of(optional), 2)));
        when(itemCompletionRepository.findByEnrollmentIdAndIsCompletedTrue(9L)).thenReturn(List.of(
                completion(optional)));

        assertEquals(1, progressService.countCompletedModules(enrollment, structure));
    }

    @Test
    void hasCertificateChecksRepository() {
        when(certificateRepository.findByEnrollmentId(9L)).thenReturn(Optional.of(new Certificate()));
        assertTrue(progressService.hasCertificate(enrollment));

        when(certificateRepository.findByEnrollmentId(9L)).thenReturn(Optional.empty());
        assertFalse(progressService.hasCertificate(enrollment));
    }

    @Test
    void countCompletedModulesWithoutEnrollmentIsZero() {
        assertEquals(0, progressService.countCompletedModules(null, null));
    }

    private ModuleItem moduleItem(Long id) {
        ModuleItem moduleItem = new ModuleItem();
        moduleItem.setId(id);
        moduleItem.setIsMandatory(true);
        return moduleItem;
    }

    private ItemCompletion completion(ModuleItem moduleItem) {
        return ItemCompletion.builder()
                .enrollment(enrollment)
                .moduleItem(moduleItem)
                .isCompleted(true)
                .build();
    }
}
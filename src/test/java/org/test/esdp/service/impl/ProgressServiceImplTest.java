package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ItemCompletion;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.CertificateService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressServiceImplTest {

    @Mock
    private ItemCompletionRepository itemCompletionRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CertificateService certificateService;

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
                .saveAndFlush(any(ItemCompletion.class));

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
}
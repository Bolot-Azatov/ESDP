package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.repository.ModuleItemRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificateServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private ModuleItemRepository moduleItemRepository;

    @Mock
    private ItemCompletionRepository itemCompletionRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private CertificateServiceImpl service;

    private Enrollment enrollment;

    @BeforeEach
    void init() {
        Course course = new Course();
        course.setId(5L);

        enrollment = new Enrollment();
        enrollment.setId(9L);
        enrollment.setCourse(course);
    }

    @Test
    void doesNotIssueUntilAllMandatoryItemsAreCompleted() {
        when(certificateRepository.findByEnrollmentId(9L))
                .thenReturn(Optional.empty());

        when(moduleItemRepository.countActiveMandatoryByCourseId(5L))
                .thenReturn(3L);

        when(itemCompletionRepository.countCompletedMandatory(9L))
                .thenReturn(2L);

        assertTrue(service.issueIfCompleted(enrollment).isEmpty());

        verify(certificateRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void doesNotIssueCertificateForEmptyCourse() {
        when(certificateRepository.findByEnrollmentId(9L))
                .thenReturn(Optional.empty());

        when(moduleItemRepository.countActiveMandatoryByCourseId(5L))
                .thenReturn(0L);

        assertTrue(service.issueIfCompleted(enrollment).isEmpty());

        verify(itemCompletionRepository, never())
                .countCompletedMandatory(any());

        verify(certificateRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void existingCertificateIsReusedWithoutCreatingAnother() {
        Certificate existing = Certificate.builder()
                .enrollment(enrollment)
                .certificateNumber("BE-2026-000111")
                .build();

        when(certificateRepository.findByEnrollmentId(9L))
                .thenReturn(Optional.of(existing));

        assertSame(
                existing,
                service.issueIfCompleted(enrollment).orElseThrow()
        );

        verify(moduleItemRepository, never())
                .countActiveMandatoryByCourseId(any());

        verify(certificateRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void completedCourseIssuesCertificateWithRealIdAndVerificationCode() {
        when(certificateRepository.findByEnrollmentId(9L))
                .thenReturn(Optional.empty());

        when(moduleItemRepository.countActiveMandatoryByCourseId(5L))
                .thenReturn(3L);

        when(itemCompletionRepository.countCompletedMandatory(9L))
                .thenReturn(3L);

        when(certificateRepository.saveAndFlush(any(Certificate.class)))
                .thenAnswer(invocation -> {
                    Certificate certificate = invocation.getArgument(0);

                    if (certificate.getId() == null) {
                        certificate.setId(123L);
                    }

                    return certificate;
                });

        Certificate certificate =
                service.issueIfCompleted(enrollment).orElseThrow();

        assertEquals(
                "BE-" + LocalDate.now(clock).getYear() + "-000123",
                certificate.getCertificateNumber()
        );

        assertEquals(
                LocalDate.now(clock),
                certificate.getIssuedDate()
        );

        assertSame(
                enrollment,
                certificate.getEnrollment()
        );

        assertTrue(
                certificate.getVerificationCode().matches("[0-9a-f]{12}")
        );

        assertEquals(
                "/certificates/" + certificate.getVerificationCode() + ".pdf",
                certificate.getPdfUrl()
        );

        verify(certificateRepository, times(2))
                .saveAndFlush(any(Certificate.class));
    }

    @Test
    void certificateNumberIsBasedOnCertificateIdNotEnrollmentId() {
        when(certificateRepository.findByEnrollmentId(9L))
                .thenReturn(Optional.empty());

        when(moduleItemRepository.countActiveMandatoryByCourseId(5L))
                .thenReturn(1L);

        when(itemCompletionRepository.countCompletedMandatory(9L))
                .thenReturn(1L);

        when(certificateRepository.saveAndFlush(any(Certificate.class)))
                .thenAnswer(invocation -> {
                    Certificate certificate = invocation.getArgument(0);

                    if (certificate.getId() == null) {
                        certificate.setId(42L);
                    }

                    return certificate;
                });

        assertEquals(
                "BE-" + LocalDate.now(clock).getYear() + "-000042",
                service.issueIfCompleted(enrollment)
                        .orElseThrow()
                        .getCertificateNumber()
        );
    }

    @Test
    void newYearFiveAmInBishkekUsesNewYearForNumberAndDate() {
        Clock bishkekNewYear = Clock.fixed(
                Instant.parse("2026-12-31T23:00:00Z"),
                ZoneId.of("Asia/Bishkek")
        );
        CertificateServiceImpl bishkekService = new CertificateServiceImpl(
                certificateRepository, moduleItemRepository, itemCompletionRepository, bishkekNewYear
        );

        when(certificateRepository.findByEnrollmentId(9L)).thenReturn(Optional.empty());
        when(moduleItemRepository.countActiveMandatoryByCourseId(5L)).thenReturn(1L);
        when(itemCompletionRepository.countCompletedMandatory(9L)).thenReturn(1L);
        when(certificateRepository.saveAndFlush(any(Certificate.class)))
                .thenAnswer(invocation -> {
                    Certificate certificate = invocation.getArgument(0);
                    if (certificate.getId() == null) {
                        certificate.setId(7L);
                    }
                    return certificate;
                });

        Certificate certificate = bishkekService.issueIfCompleted(enrollment).orElseThrow();

        assertEquals(LocalDate.of(2027, 1, 1), certificate.getIssuedDate());
        assertEquals("BE-2027-000007", certificate.getCertificateNumber());
    }
}
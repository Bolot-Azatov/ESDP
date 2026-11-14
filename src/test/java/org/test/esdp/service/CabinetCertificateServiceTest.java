package org.test.esdp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.dto.StudentCertificateView;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.service.impl.CabinetCertificateServiceImpl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CabinetCertificateServiceTest {

    @TempDir
    Path uploadDir;

    @Mock
    CertificateRepository repository;

    @Mock
    ContentTranslationService translations;

    @InjectMocks
    CabinetCertificateServiceImpl service;

    private User alice;
    private Certificate aliceCertificate;

    @BeforeEach
    void setUp() {

        ReflectionTestUtils.setField(
                service,
                "uploadDir",
                uploadDir.toString()
        );

        alice = new User();
        alice.setId(7L);

        Course course = new Course();
        course.setId(12L);
        course.setTitle("Тестовый курс");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(24L);
        enrollment.setUser(alice);
        enrollment.setCourse(course);

        aliceCertificate = Certificate.builder()
                .enrollment(enrollment)
                .certificateNumber("BE-2026-000001")
                .issuedDate(LocalDate.of(2026, 11, 12))
                .verificationCode("123456abcdef")
                .pdfUrl("/certificates/123456abcdef.pdf")
                .build();

        aliceCertificate.setId(1L);
    }

    @Test
    void listIsRestrictedToAuthenticatedUserId() {

        when(repository.findAllForUser(7L))
                .thenReturn(List.of(aliceCertificate));

        when(translations.getCourseTitle(
                aliceCertificate.getEnrollment().getCourse(),
                ContentLanguage.RU
        )).thenReturn("Тестовый курс");

        List<StudentCertificateView> result =
                service.getStudentCertificates(
                        alice,
                        ContentLanguage.RU
                );

        assertEquals(1, result.size());

        assertEquals(
                "Тестовый курс",
                result.get(0).getCourseTitle()
        );

        assertEquals(
                "BE-2026-000001",
                result.get(0).getCertificateNumber()
        );

        assertFalse(result.get(0).isPdfAvailable());

        verify(repository).findAllForUser(7L);
        verify(repository, never()).findAll();
    }

    @Test
    void userCannotFetchAnotherUsersCertificate() {

        when(repository.findOwnedById(99L, 7L))
                .thenReturn(Optional.empty());

        assertTrue(
                service.findOwnedById(
                        99L,
                        alice.getId()
                ).isEmpty()
        );

        verify(repository).findOwnedById(99L, 7L);
    }

    @Test
    void downloadBecomesAvailableWhenPdfFileExists()
            throws Exception {

        Path folder = Files.createDirectories(
                uploadDir.resolve("certificates")
        );

        Files.write(
                folder.resolve("123456abcdef.pdf"),
                new byte[]{37, 80, 68, 70}
        );

        assertTrue(
                service.isPdfAvailable(aliceCertificate)
        );
    }

    @Test
    void invalidPdfLocationIsNotServed() {

        aliceCertificate.setPdfUrl("/secret.pdf");

        assertFalse(
                service.isPdfAvailable(aliceCertificate)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getPdfPath(aliceCertificate)
        );
    }
}
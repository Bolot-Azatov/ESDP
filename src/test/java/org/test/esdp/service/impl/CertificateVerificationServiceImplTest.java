package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CertificateVerificationView;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.service.ContentTranslationService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CertificateVerificationServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;
    @Mock
    private ContentTranslationService contentTranslationService;
    @InjectMocks
    private CertificateVerificationServiceImpl service;

    @Test
    void findsCertificateByCode() {
        Course course = Course.builder().title("Курс").build();
        User student = new User();
        student.setFirstName("Айбек");
        student.setLastName("Осмонов");
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        Certificate certificate = new Certificate();
        certificate.setEnrollment(enrollment);
        certificate.setIssuedDate(LocalDate.of(2026, 11, 5));
        when(certificateRepository.findByVerificationCode("ABC123")).thenReturn(Optional.of(certificate));
        when(contentTranslationService.getCourseTitle(course, ContentLanguage.EN)).thenReturn("Course");

        CertificateVerificationView view = service.findByCode("ABC123", ContentLanguage.EN).orElseThrow();

        assertEquals("Айбек Осмонов", view.getStudentName());
        assertEquals("Course", view.getCourseTitle());
        assertEquals("05.11.2026", view.getIssuedDate());
    }

    @Test
    void unknownCodeReturnsEmpty() {
        when(certificateRepository.findByVerificationCode("NONE")).thenReturn(Optional.empty());

        assertTrue(service.findByCode("NONE", ContentLanguage.RU).isEmpty());
        verifyNoInteractions(contentTranslationService);
    }
}

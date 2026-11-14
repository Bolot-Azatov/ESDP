package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CertificateVerificationView;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.service.CertificateVerificationService;
import org.test.esdp.service.ContentTranslationService;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CertificateVerificationServiceImpl implements CertificateVerificationService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final CertificateRepository certificateRepository;
    private final ContentTranslationService contentTranslationService;

    @Override
    @Transactional(readOnly = true)
    public Optional<CertificateVerificationView> findByCode(
            String code,
            ContentLanguage language
    ) {
        return certificateRepository.findByVerificationCode(code)
                .map(certificate -> toView(certificate, language));
    }

    private CertificateVerificationView toView(
            Certificate certificate,
            ContentLanguage language
    ) {
        Enrollment enrollment = certificate.getEnrollment();
        User student = enrollment.getUser();

        String studentName = (
                student.getFirstName() + " " + student.getLastName()
        ).trim();

        String courseTitle = contentTranslationService.getCourseTitle(
                enrollment.getCourse(),
                language
        );

        return new CertificateVerificationView(
                studentName,
                courseTitle,
                certificate.getIssuedDate().format(DATE_FORMAT)
        );
    }
}
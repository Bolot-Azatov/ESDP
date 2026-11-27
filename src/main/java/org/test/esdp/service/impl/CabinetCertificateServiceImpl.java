package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.PendingCertificateView;
import org.test.esdp.dto.StudentCertificateView;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CabinetCertificateService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CabinetCertificateServiceImpl implements CabinetCertificateService {

    private final CertificateRepository certificateRepository;
    private final ContentTranslationService contentTranslationService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ItemCompletionRepository itemCompletionRepository;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @Override
    @Transactional(readOnly = true)
    public List<StudentCertificateView> getStudentCertificates(
            User user,
            ContentLanguage language
    ) {
        return certificateRepository.findAllForUser(user.getId())
                .stream()
                .map(certificate -> new StudentCertificateView(
                        certificate.getId(),
                        contentTranslationService.getCourseTitle(
                                certificate.getEnrollment().getCourse(),
                                language
                        ),
                        certificate.getCertificateNumber(),
                        certificate.getIssuedDate(),
                        isPdfAvailable(certificate)
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingCertificateView> getPendingCertificates(
            User user,
            ContentLanguage language
    ) {
        List<PendingCertificateView> result = new ArrayList<>();

        for (Enrollment enrollment : accessService.getActiveEnrollments(user)) {
            if (certificateRepository.findByEnrollmentId(enrollment.getId()).isPresent()) {
                continue;
            }

            CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
            int required = structure.mandatoryCount();
            int completed = (int) itemCompletionRepository.countCompletedMandatory(enrollment.getId());

            int percent = 0;
            if (required > 0) {
                percent = Math.min(100, completed * 100 / required);
            }

            result.add(new PendingCertificateView(
                    enrollment.getCourse().getId(),
                    contentTranslationService.getCourseTitle(enrollment.getCourse(), language),
                    completed,
                    required,
                    percent
            ));
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Certificate> findOwnedById(
            Long certificateId,
            Long userId
    ) {
        return certificateRepository.findOwnedById(
                certificateId,
                userId
        );
    }

    @Override
    public Path getPdfPath(Certificate certificate) {
        String code = certificate.getVerificationCode();

        if (code == null
                || !code.matches("[a-fA-F0-9]{12}")
                || !("/certificates/" + code + ".pdf")
                .equals(certificate.getPdfUrl())) {
            throw new IllegalArgumentException(
                    "Некорректный путь сертификата"
            );
        }

        Path base = Path.of(uploadDir)
                .toAbsolutePath()
                .normalize();

        return base.resolve("certificates")
                .resolve(code + ".pdf")
                .normalize();
    }

    @Override
    public boolean isPdfAvailable(Certificate certificate) {
        try {
            Path path = getPdfPath(certificate);

            return Files.isRegularFile(path)
                    && Files.isReadable(path);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Certificate> findForPdf(Long certificateId) {
        return certificateRepository.findWithDetailsById(certificateId);
    }
}
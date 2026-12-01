package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.Enrollment;
import org.test.esdp.repository.CertificateRepository;
import org.test.esdp.repository.ItemCompletionRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.service.CertificateService;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final ModuleItemRepository moduleItemRepository;
    private final ItemCompletionRepository itemCompletionRepository;
    private final Clock clock;

    @Override
    @Transactional
    public Optional<Certificate> issueIfCompleted(Enrollment enrollment) {

        if (enrollment == null
                || enrollment.getId() == null
                || enrollment.getCourse() == null
                || enrollment.getCourse().getId() == null) {

            throw new IllegalArgumentException(
                    "Не указано зачисление с курсом"
            );
        }

        Long enrollmentId = enrollment.getId();


        Optional<Certificate> existing =
                certificateRepository.findByEnrollmentId(enrollmentId);

        if (existing.isPresent()) {
            return existing;
        }


        long required =
                moduleItemRepository.countActiveMandatoryByCourseId(
                        enrollment.getCourse().getId()
                );


        if (required == 0) {
            return Optional.empty();
        }


        long completed =
                itemCompletionRepository.countCompletedMandatory(enrollmentId);


        if (completed < required) {
            return Optional.empty();
        }


        LocalDate date = LocalDate.now(clock);

        String code = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);


        Certificate certificate = Certificate.builder()
                .enrollment(enrollment)
                .issuedDate(date)
                .certificateNumber("PENDING-" + UUID.randomUUID())
                .verificationCode(code)
                .pdfUrl("/certificates/" + code + ".pdf")
                .build();

        certificate = certificateRepository.saveAndFlush(certificate);


        certificate.setCertificateNumber(
                String.format(
                        Locale.ROOT,
                        "BE-%d-%06d",
                        date.getYear(),
                        certificate.getId()
                )
        );


        return Optional.of(
                certificateRepository.saveAndFlush(certificate)
        );
    }
}
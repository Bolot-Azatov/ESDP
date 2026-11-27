package org.test.esdp.service;

import org.test.esdp.dto.PendingCertificateView;
import org.test.esdp.dto.StudentCertificateView;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public interface CabinetCertificateService {

    List<StudentCertificateView> getStudentCertificates(
            User user,
            ContentLanguage language
    );

    List<PendingCertificateView> getPendingCertificates(
            User user,
            ContentLanguage language
    );

    Optional<Certificate> findOwnedById(
            Long certificateId,
            Long userId
    );

    Path getPdfPath(Certificate certificate);

    boolean isPdfAvailable(Certificate certificate);

    Optional<Certificate> findForPdf(Long certificateId);
}
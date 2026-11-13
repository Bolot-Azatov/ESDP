package org.test.esdp.service;

import org.test.esdp.dto.CertificateVerificationView;
import org.test.esdp.model.ContentLanguage;

import java.util.Optional;

public interface CertificateVerificationService {

    Optional<CertificateVerificationView> findByCode(
            String code,
            ContentLanguage language
    );
}
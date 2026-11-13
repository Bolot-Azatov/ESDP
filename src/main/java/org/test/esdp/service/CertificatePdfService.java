package org.test.esdp.service;

import org.test.esdp.model.Certificate;

public interface CertificatePdfService {

    byte[] build(Certificate certificate);
}

package org.test.esdp.service;

import org.test.esdp.model.Certificate;
import org.test.esdp.model.Enrollment;

import java.util.Optional;

public interface CertificateService {

    Optional<Certificate> issueIfCompleted(Enrollment enrollment);
}
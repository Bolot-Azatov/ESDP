package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CertificateVerificationView {

    private final String studentName;
    private final String courseTitle;
    private final String issuedDate;
}
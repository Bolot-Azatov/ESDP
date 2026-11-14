package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class StudentCertificateView {

    private final Long id;

    private final String courseTitle;

    private final String certificateNumber;

    private final LocalDate issuedDate;

    private final boolean pdfAvailable;
}
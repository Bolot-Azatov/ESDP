package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CertificatePdfServiceImplTest {

    private final CertificatePdfServiceImpl pdfService = new CertificatePdfServiceImpl("https://brain.test/");

    @Test
    void buildReturnsPdfFile() {
        byte[] pdf = pdfService.build(certificate());

        assertTrue(pdf.length > 1000);
        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    void pdfHasOneLandscapePage() throws IOException {
        PdfReader reader = new PdfReader(pdfService.build(certificate()));

        assertEquals(1, reader.getNumberOfPages());
        Rectangle page = reader.getPageSizeWithRotation(1);
        assertTrue(page.getWidth() > page.getHeight());
        reader.close();
    }

    @Test
    void pdfContainsStudentCourseNumberDateAndVerifyLink() throws IOException {
        String text = textOf(pdfService.build(certificate()));

        assertTrue(text.contains("Айбек Осмонов"));
        assertTrue(text.contains("Нейрофитнес"));
        assertTrue(text.contains("BE-2026-0001"));
        assertTrue(text.contains("05.11.2026"));
        assertTrue(text.contains("https://brain.test/certificates/verify/abc123"));
    }

    @Test
    void extraSpacesInNameAreRemoved() throws IOException {
        Certificate certificate = certificate();
        certificate.getEnrollment().getUser().setFirstName("  Айбек   ");
        certificate.getEnrollment().getUser().setLastName(null);

        String text = textOf(pdfService.build(certificate));

        assertTrue(text.contains("Айбек"));
        assertFalse(text.contains("Осмонов"));
    }

    @Test
    void missingDataThrowsError() {
        Certificate withoutDate = certificate();
        withoutDate.setIssuedDate(null);
        Certificate withoutEnrollment = certificate();
        withoutEnrollment.setEnrollment(null);

        assertThrows(NullPointerException.class, () -> pdfService.build(null));
        assertThrows(NullPointerException.class, () -> pdfService.build(withoutDate));
        assertThrows(NullPointerException.class, () -> pdfService.build(withoutEnrollment));
    }

    private String textOf(byte[] pdf) throws IOException {
        PdfReader reader = new PdfReader(pdf);
        String text = new PdfTextExtractor(reader).getTextFromPage(1);
        reader.close();
        return text;
    }

    private Certificate certificate() {
        User user = new User();
        user.setFirstName("Айбек");
        user.setLastName("Осмонов");

        Course course = Course.builder().title("Нейрофитнес").build();

        Enrollment enrollment = Enrollment.builder().user(user).course(course).build();

        return Certificate.builder()
                .enrollment(enrollment)
                .certificateNumber("BE-2026-0001")
                .issuedDate(LocalDate.of(2026, 11, 5))
                .verificationCode("abc123")
                .build();
    }
}

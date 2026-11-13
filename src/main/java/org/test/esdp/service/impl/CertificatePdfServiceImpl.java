package org.test.esdp.service.impl;

import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.PageSize;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfContentByte;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.service.CertificatePdfService;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Service
public class CertificatePdfServiceImpl implements CertificatePdfService {

    private static final String FONT_PATH = "fonts/DejaVuSans.ttf";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final String baseUrl;

    public CertificatePdfServiceImpl(
            @Value("${app.base-url}") String baseUrl
    ) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    public byte[] build(Certificate certificate) {

        Objects.requireNonNull(certificate, "certificate");

        Enrollment enrollment = Objects.requireNonNull(
                certificate.getEnrollment(), "enrollment"
        );

        User user = Objects.requireNonNull(
                enrollment.getUser(), "user"
        );

        Course course = Objects.requireNonNull(
                enrollment.getCourse(), "course"
        );

        Objects.requireNonNull(
                certificate.getIssuedDate(), "issuedDate"
        );

        String fullName = (
                value(user.getFirstName()) + " " +
                        value(user.getLastName())
        ).trim();

        String courseTitle = value(course.getTitle());

        String verifyUrl = baseUrl
                + "/certificates/verify/"
                + value(certificate.getVerificationCode());

        Document document = new Document(PageSize.A4.rotate());

        try (ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            BaseFont font = loadFont();

            PdfWriter writer = PdfWriter.getInstance(
                    document, output
            );

            document.open();

            PdfContentByte canvas = writer.getDirectContent();

            float width = document.getPageSize().getWidth();
            float height = document.getPageSize().getHeight();
            float middle = width / 2f;


            canvas.setColorFill(new Color(248, 251, 247));
            canvas.rectangle(0, 0, width, height);
            canvas.fill();


            canvas.setColorStroke(new Color(32, 100, 83));
            canvas.setLineWidth(3f);

            canvas.rectangle(
                    30, 30,
                    width - 60,
                    height - 60
            );
            canvas.stroke();


            canvas.setLineWidth(1f);

            canvas.rectangle(
                    39, 39,
                    width - 78,
                    height - 78
            );
            canvas.stroke();


            text(
                    canvas, font,
                    "Brain Ecology",
                    middle, 475,
                    28, 650,
                    new Color(32, 100, 83)
            );


            text(
                    canvas, font,
                    "СЕРТИФИКАТ",
                    middle, 407,
                    36, 650,
                    new Color(34, 58, 51)
            );

            text(
                    canvas, font,
                    "Настоящим подтверждается, что",
                    middle, 356,
                    15, 670,
                    new Color(67, 75, 70)
            );


            text(
                    canvas, font,
                    fullName,
                    middle, 306,
                    27, 700,
                    new Color(30, 62, 51)
            );

            text(
                    canvas, font,
                    "успешно завершил(а) курс",
                    middle, 265,
                    15, 680,
                    new Color(67, 75, 70)
            );


            text(
                    canvas, font,
                    courseTitle,
                    middle, 218,
                    23, 700,
                    new Color(30, 62, 51)
            );


            text(
                    canvas, font,
                    "Дата выдачи: " +
                            DATE_FORMAT.format(
                                    certificate.getIssuedDate()
                            ),
                    middle, 150,
                    13, 700,
                    Color.DARK_GRAY
            );


            text(
                    canvas, font,
                    "Номер: " +
                            value(certificate.getCertificateNumber()),
                    middle, 124,
                    13, 700,
                    Color.DARK_GRAY
            );


            text(
                    canvas, font,
                    "Проверить: " + verifyUrl,
                    middle, 83,
                    11, 720,
                    new Color(32, 100, 83)
            );

            document.close();

            return output.toByteArray();

        } catch (IOException | DocumentException exception) {
            throw new IllegalStateException(
                    "Не удалось сформировать PDF сертификата",
                    exception
            );
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    private static BaseFont loadFont()
            throws IOException, DocumentException {

        try (InputStream input =
                     new ClassPathResource(FONT_PATH).getInputStream()) {

            return BaseFont.createFont(
                    "DejaVuSans.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    false,
                    input.readAllBytes(),
                    null
            );
        }
    }

    private static String value(String value) {
        return value == null
                ? ""
                : value.replaceAll("\\s+", " ").trim();
    }

    private static void text(
            PdfContentByte canvas,
            BaseFont font,
            String content,
            float x,
            float y,
            float preferredSize,
            float maxWidth,
            Color color
    ) {
        float widthAtOnePoint = font.getWidthPoint(content, 1f);

        float size = widthAtOnePoint > 0
                ? Math.min(preferredSize, maxWidth / widthAtOnePoint)
                : preferredSize;

        canvas.beginText();
        canvas.setColorFill(color);
        canvas.setFontAndSize(font, size);

        canvas.showTextAligned(
                PdfContentByte.ALIGN_CENTER,
                content,
                x, y, 0
        );

        canvas.endText();
    }
}
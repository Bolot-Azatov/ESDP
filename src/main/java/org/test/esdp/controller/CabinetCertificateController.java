package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Certificate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.service.CabinetCertificateService;
import org.test.esdp.service.CertificatePdfService;
import org.test.esdp.service.UserService;

import java.nio.file.Path;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cabinet/certificates")
public class CabinetCertificateController {

    private final UserService userService;
    private final CabinetCertificateService certificateService;
    private final CertificatePdfService certificatePdfService;

    @GetMapping
    public String certificates(
            Authentication authentication,
            Locale locale,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute(
                "certificates",
                certificateService.getStudentCertificates(
                        user,
                        ContentLanguage.from(locale)
                )
        );

        model.addAttribute(
                "pending",
                certificateService.getPendingCertificates(
                        user,
                        ContentLanguage.from(locale)
                )
        );

        return "cabinet/certificates";
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());

        Certificate certificate = certificateService
                .findOwnedById(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND)
                );

        if (!certificateService.isPdfAvailable(certificate)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "PDF ещё не сформирован"
            );
        }

        Path path = certificateService.getPdfPath(certificate);

        String fileName =
                certificate.getCertificateNumber() + ".pdf";

        Resource resource = new FileSystemResource(path);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\""
                )
                .body(resource);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(
            @PathVariable Long id,
            Authentication authentication
    ) {
        User user = userService.getByEmail(
                authentication.getName()
        );

        Certificate certificate = certificateService
                .findForPdf(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND
                        )
                );

        if (!java.util.Objects.equals(
                certificate.getEnrollment().getUser().getId(),
                user.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN
            );
        }

        byte[] bytes = certificatePdfService.build(certificate);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + certificate.getCertificateNumber()
                                + ".pdf\""
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(bytes);
    }


}
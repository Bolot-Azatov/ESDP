package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.service.CertificateVerificationService;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class CertificateVerificationController {

    private final CertificateVerificationService certificateVerificationService;

    @GetMapping("/certificates/verify/{code}")
    public String verify(
            @PathVariable String code,
            Locale locale,
            Model model
    ) {
        certificateVerificationService.findByCode(
                code,
                ContentLanguage.from(locale)
        ).ifPresent(certificate -> model.addAttribute("certificate", certificate));

        return "certificate-verification";
    }
}
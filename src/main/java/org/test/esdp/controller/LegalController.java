package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.service.SitePageService;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class LegalController {

    private final SitePageService sitePageService;

    @GetMapping("/legal/offer")
    public String offer(Locale locale, Model model) {
        model.addAttribute("page", sitePageService.getPage("legal-offer", ContentLanguage.from(locale)));
        return "legal/offer";
    }

    @GetMapping("/legal/privacy")
    public String privacy(Locale locale, Model model) {
        model.addAttribute("page", sitePageService.getPage("legal-privacy", ContentLanguage.from(locale)));
        return "legal/privacy";
    }

    @GetMapping("/legal/personal-data")
    public String personalData(Locale locale, Model model) {
        model.addAttribute("page", sitePageService.getPage("legal-personal-data", ContentLanguage.from(locale)));
        return "legal/personal-data";
    }
}
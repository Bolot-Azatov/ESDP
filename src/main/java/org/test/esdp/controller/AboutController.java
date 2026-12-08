package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.SitePageService;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class AboutController {

    private final CourseService courseService;
    private final SitePageService sitePageService;

    @GetMapping("/about")
    public String about(Locale locale, Model model) {
        model.addAttribute("page", sitePageService.getPage("about", ContentLanguage.from(locale)));
        return "about";
    }

    @GetMapping("/expert")
    public String expert(Locale locale, Model model) {
        model.addAttribute("page", sitePageService.getPage("expert", ContentLanguage.from(locale)));
        return "expert";
    }

    @GetMapping("/corporate")
    public String corporate(HttpServletRequest request, Locale locale, Model model) {
        request.getSession();
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrf != null) {
            csrf.getToken();
        }

        model.addAttribute("corporateCourses", courseService.findPublishedCourses());
        model.addAttribute("page", sitePageService.getPage("corporate", ContentLanguage.from(locale)));

        if (!model.containsAttribute("corporateRequestForm")) {
            model.addAttribute("corporateRequestForm", new CorporateRequestForm());
        }

        return "corporate";
    }

    @PostMapping("/corporate")
    public String corporateRateLimited(
            HttpServletRequest request,
            HttpServletResponse response,
            Locale locale,
            Model model
    ) {

        Object minutes = request.getAttribute("rateLimitMinutes");

        if (minutes == null) {
            return "redirect:/corporate";
        }

        response.setStatus(429);

        model.addAttribute("rateLimitMinutes", minutes);

        model.addAttribute(
                "corporateRequestForm",
                request.getAttribute("rateLimitedCorporateForm")
        );

        return corporate(request, locale, model);
    }
}

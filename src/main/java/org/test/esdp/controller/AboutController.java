package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.service.CourseService;

@Controller
@RequiredArgsConstructor
public class AboutController {

    private final CourseService courseService;

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/expert")
    public String expert() {
        return "expert";
    }

    @GetMapping("/corporate")
    public String corporate(HttpServletRequest request, Model model) {
        request.getSession();
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrf != null) {
            csrf.getToken();
        }

        model.addAttribute("corporateCourses", courseService.findPublishedCourses());

        if (!model.containsAttribute("corporateRequestForm")) {
            model.addAttribute("corporateRequestForm", new CorporateRequestForm());
        }

        return "corporate";
    }
}

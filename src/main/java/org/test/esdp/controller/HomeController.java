package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.dto.CourseText;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.SitePageService;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpServletResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CourseService courseService;
    private final ContentTranslationService contentTranslationService;
    private final MarkdownService markdownService;
    private final SitePageService sitePageService;

    @GetMapping("/")
    public String index(HttpServletRequest request, Locale locale, Model model) {
        request.getSession();
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrf != null) {
            csrf.getToken();
        }

        List<Course> courses = courseService.findPublishedCourses();

        Map<Long, CourseText> texts = contentTranslationService.getCourseTexts(
                courses,
                ContentLanguage.from(locale)
        );

        Map<String, String> cardTitles = new HashMap<>();
        Map<String, String> cardTexts = new HashMap<>();

        for (Course course : courses) {
            CourseText text = texts.get(course.getId());
            if (text != null) {
                cardTitles.put(String.valueOf(course.getId()), text.getTitle());
                cardTexts.put(String.valueOf(course.getId()), markdownService.toPlainText(text.getDescription()));
            }
        }

        model.addAttribute("courses", courses);
        model.addAttribute("cardTitles", cardTitles);
        model.addAttribute("cardTexts", cardTexts);
        model.addAttribute("corporateCourses", courses);
        model.addAttribute("directions", courseService.getDirections());
        model.addAttribute("expertPage", sitePageService.getPage("expert", ContentLanguage.from(locale)));

        if (!model.containsAttribute("corporateRequestForm")) {
            model.addAttribute("corporateRequestForm", new CorporateRequestForm());
        }

        return "index";
    }

    @PostMapping("/")
    public String indexRateLimited(
            HttpServletRequest request,
            HttpServletResponse response,
            Locale locale,
            Model model
    ) {

        Object minutes = request.getAttribute("rateLimitMinutes");

        if (minutes == null) {
            return "redirect:/";
        }

        response.setStatus(429);

        model.addAttribute("rateLimitMinutes", minutes);

        model.addAttribute(
                "corporateRequestForm",
                request.getAttribute("rateLimitedCorporateForm")
        );

        return index(request, locale, model);
    }
}

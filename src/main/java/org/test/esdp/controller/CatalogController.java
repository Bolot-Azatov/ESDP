package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Course;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CourseRepository courseRepository;
    private final CourseService courseService;
    private final AccessService accessService;
    private final UserService userService;
    private final MarkdownService markdownService;

    @GetMapping("/courses")
    public String courses(Model model) {
        List<Course> courses = courseRepository.findByIsPublishedTrueOrderBySortOrderAsc();

        // Описание в карточке — без markdown-разметки (без ** и ##)
        Map<String, String> cardTexts = new HashMap<>();
        for (Course course : courses) {
            cardTexts.put(String.valueOf(course.getId()), markdownService.toPlainText(course.getDescription()));
        }

        model.addAttribute("courses", courses);
        model.addAttribute("cardTexts", cardTexts);
        return "courses";
    }

    @GetMapping("/courses/{id}")
    public String course(@PathVariable Long id, Authentication authentication, Model model) {
        CourseStructure structure = courseService.getStructure(id);
        Course course = structure.getCourse();

        if (!Boolean.TRUE.equals(course.getIsPublished())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден");
        }

        boolean hasAccess = false;
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            User user = userService.getByEmail(authentication.getName());
            hasAccess = accessService.hasAccess(user, id);
        }

        model.addAttribute("course", course);
        model.addAttribute("descriptionHtml", markdownService.toHtml(course.getDescription()));
        model.addAttribute("structure", structure);
        model.addAttribute("hasAccess", hasAccess);
        return "course";
    }
}
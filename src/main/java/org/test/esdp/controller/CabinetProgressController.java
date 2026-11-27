package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.StateScale;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressSummaryService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class CabinetProgressController {

    private final UserService userService;
    private final AccessService accessService;
    private final ProgressSummaryService progressSummaryService;
    private final ContentTranslationService contentTranslationService;
    private final CourseService courseService;

    @ModelAttribute
    public void addScale(Model model) {
        model.addAttribute("scaleMin", StateScale.MIN);
        model.addAttribute("scaleMax", StateScale.MAX);
    }

    @GetMapping("/cabinet/progress")
    public String progress(
            @RequestParam(required = false) Long courseId,
            Authentication authentication,
            Locale locale,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());
        List<Course> courses = accessService.getActiveEnrollments(user).stream()
                .map(Enrollment::getCourse)
                .toList();

        model.addAttribute("courses", courses);

        if (courses.isEmpty()) {
            return "cabinet/progress";
        }

        Course selected = courses.stream()
                .filter(course -> course.getId().equals(courseId))
                .findFirst()
                .orElse(courses.get(0));

        Map<String, String> courseTitles = new HashMap<>();
        contentTranslationService.getCourseTexts(courses, ContentLanguage.from(locale))
                .forEach((id, text) -> courseTitles.put(String.valueOf(id), text.getTitle()));

        model.addAttribute("selectedCourse", selected);
        model.addAttribute("courseTitles", courseTitles);
        Map<String, String> moduleTitles = new HashMap<>();
        CourseStructure structure = courseService.getStructure(selected.getId());
        if (structure != null) {
            CourseTexts texts = contentTranslationService.getTexts(structure, ContentLanguage.from(locale));
            if (texts != null) {
                for (ModuleView module : structure.getModules()) {
                    moduleTitles.put(String.valueOf(module.getModule().getId()), texts.module(module.getModule()).getTitle());
                }
            }
        }

        model.addAttribute("moduleTitles", moduleTitles);
        model.addAttribute("summary", progressSummaryService.build(user, selected.getId()));
        return "cabinet/progress";
    }
}

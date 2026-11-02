package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.MyCourseView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.UserService;

import java.util.List;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class CabinetController {

    private final UserService userService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final ContentTranslationService contentTranslationService;

    @GetMapping("/cabinet")
    public String cabinet(Authentication authentication, Locale locale, Model model) {
        User user = userService.getByEmail(authentication.getName());
        List<Enrollment> enrollments = accessService.getActiveEnrollments(user);

        if (enrollments.isEmpty()) {
            model.addAttribute("hasCourses", false);
            return "cabinet";
        }

        Enrollment enrollment = enrollments.get(0);
        CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
        ModuleItem lastItem = progressService.getLastOpenedItem(enrollment, structure);

        model.addAttribute("hasCourses", true);
        model.addAttribute("course", structure.getCourse());
        model.addAttribute("courseTitle",
                contentTranslationService.getCourseTitle(structure.getCourse(), ContentLanguage.from(locale)));
        model.addAttribute("percent", progressService.getProgressPercent(enrollment, structure));
        model.addAttribute("lastItem", lastItem);
        model.addAttribute("moduleNumber", lastItem != null ? structure.moduleOf(lastItem).getNumber() : 0);
        model.addAttribute("moduleCount", structure.getModules().size());

        return "cabinet";
    }

    @GetMapping("/cabinet/courses")
    public String myCourses(Authentication authentication, Locale locale, Model model) {
        User user = userService.getByEmail(authentication.getName());
        ContentLanguage language = ContentLanguage.from(locale);

        List<MyCourseView> courses = accessService.getActiveEnrollments(user).stream()
                .map(enrollment -> {
                    CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
                    return new MyCourseView(
                            structure.getCourse(),
                            contentTranslationService.getCourseTitle(structure.getCourse(), language),
                            progressService.getProgressPercent(enrollment, structure),
                            enrollment.getAccessEndDate(),
                            progressService.getLastOpenedItem(enrollment, structure)
                    );
                })
                .toList();

        model.addAttribute("courses", courses);

        return "my-courses";
    }
}

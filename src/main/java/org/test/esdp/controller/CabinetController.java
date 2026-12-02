package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.MyCourseView;
import org.test.esdp.dto.StudentPracticeStatsView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.*;

import java.util.ArrayList;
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
    private final TodayService todayService;
    private final PracticeService practiceService;
    private final SupportService supportService;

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
        StudentPracticeStatsView practiceStats = practiceService.getStudentStats(user, null);

        model.addAttribute("hasCourses", true);
        model.addAttribute("course", structure.getCourse());
        model.addAttribute("courseTitle",
                contentTranslationService.getCourseTitle(structure.getCourse(), ContentLanguage.from(locale)));
        model.addAttribute("percent", progressService.getProgressPercent(enrollment, structure));
        model.addAttribute("lastItem", lastItem);
        model.addAttribute("moduleNumber", lastItem != null ? structure.moduleOf(lastItem).getNumber() : 0);
        model.addAttribute("moduleCount", structure.getModules().size());
        model.addAttribute("todayTasks", todayService.getTasks(user));
        model.addAttribute("revisionCount", practiceStats.getRevisionNeededCount());
        model.addAttribute("reviewCount", practiceStats.getSubmittedCount());
        model.addAttribute("answeredCount", supportService.countAnswered(user));

        return "cabinet";
    }

    @GetMapping("/cabinet/courses")
    public String myCourses(@RequestParam(defaultValue = "all") String tab,
                            Authentication authentication,
                            Locale locale,
                            Model model) {
        User user = userService.getByEmail(authentication.getName());
        ContentLanguage language = ContentLanguage.from(locale);

        List<MyCourseView> courses = new ArrayList<>();
        for (Enrollment enrollment : accessService.getActiveEnrollments(user)) {
            CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
            int percent = progressService.getProgressPercent(enrollment, structure);

            boolean done = percent >= 100 || progressService.hasCertificate(enrollment);
            if (tab.equals("active") && done) {
                continue;
            }
            if (tab.equals("done") && !done) {
                continue;
            }

            courses.add(new MyCourseView(
                    structure.getCourse(),
                    contentTranslationService.getCourseTitle(structure.getCourse(), language),
                    percent,
                    enrollment.getAccessEndDate(),
                    progressService.getLastOpenedItem(enrollment, structure),
                    progressService.countCompletedModules(enrollment, structure),
                    structure.mandatoryModuleCount()
            ));
        }

        model.addAttribute("courses", courses);
        model.addAttribute("tab", tab);

        return "my-courses";
    }
}

package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.test.esdp.dto.RitualWeekView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.RitualService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class CabinetRitualController {

    private final RitualService ritualService;
    private final UserService userService;
    private final AccessService accessService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;
    private final MarkdownService markdownService;
    private final CourseService courseService;

    @GetMapping("/cabinet/rituals")
    public String rituals(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        List<RitualWeekView> rituals = ritualService.getWeekSummary(user);

        Map<String, String> ritualInstructionsHtml = new HashMap<>();
        for (RitualWeekView ritual : rituals) {
            ritualInstructionsHtml.put(
                    String.valueOf(ritual.getRitualId()),
                    markdownService.toHtml(ritual.getInstructions())
            );
        }

        model.addAttribute("rituals", rituals);
        model.addAttribute("ritualInstructionsHtml", ritualInstructionsHtml);
        return "cabinet/rituals";
    }

    @PostMapping("/cabinet/rituals/{ritualId}/done")
    public String markDone(@PathVariable Long ritualId, Authentication authentication) {
        User user = userService.getByEmail(authentication.getName());
        NeuroRitual ritual = ritualService.getById(ritualId);
        Long courseId = ritual.getModuleItem().getModule().getCourse().getId();

        accessService.checkAccess(user, courseId);
        courseService.getVisibleItem(courseId, ritual.getModuleItem().getId());

        ritualService.markDone(user, ritualId);

        Optional<Enrollment> enrollmentOptional = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId);
        if (enrollmentOptional.isPresent()) {
            progressService.completeItem(enrollmentOptional.get(), ritual.getModuleItem());
        }

        return "redirect:/cabinet/rituals";
    }
}
package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.UserService;

import java.util.Optional;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class LessonController {

    private final UserService userService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final EnrollmentService enrollmentService;

    @GetMapping("/learn/{courseId}/lessons/{itemId}")
    public String getLesson(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            Authentication authentication,
            Model model
    ) {

        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        ModuleView module = structure.moduleOf(item);

        if (module == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Урок не найден в этом курсе"
            );
        }

        Optional<Enrollment> enrollmentOptional =
                enrollmentService.findByUserIdAndCourseId(
                        user.getId(),
                        courseId
                );

        Set<Long> completedIds = Set.of();
        boolean canComplete = false;
        int progressPercent = 0;

        if (enrollmentOptional.isPresent()) {

            Enrollment enrollment = enrollmentOptional.get();

            progressService.markOpened(enrollment, item);

            completedIds = progressService.getCompletedIds(
                    enrollment.getId()
            );

            progressPercent = progressService.getProgressPercent(
                    enrollment,
                    structure
            );

            canComplete = true;
        }

        ModuleItem nextItem = progressService.getNextItem(
                structure,
                item
        );

        model.addAttribute("structure", structure);
        model.addAttribute("item", item);
        model.addAttribute("module", module);
        model.addAttribute("completedIds", completedIds);
        model.addAttribute("nextItem", nextItem);
        model.addAttribute("canComplete", canComplete);
        model.addAttribute("progressPercent", progressPercent);

        return "lesson";
    }


    @PostMapping("/learn/{courseId}/lessons/{itemId}/complete")
    public String completeLesson(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            Authentication authentication
    ) {

        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Урок не найден в этом курсе"
            );
        }

        Optional<Enrollment> enrollmentOptional =
                enrollmentService.findByUserIdAndCourseId(
                        user.getId(),
                        courseId
                );

        if (enrollmentOptional.isPresent()) {
            Enrollment enrollment = enrollmentOptional.get();

            progressService.completeItem(enrollment, item);
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

}

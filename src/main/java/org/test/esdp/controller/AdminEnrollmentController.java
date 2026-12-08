package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.GrantAccessForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.service.CompanyService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.UserService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminEnrollmentController {

    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final UserService userService;
    private final CompanyService companyService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/enrollments")
    public String enrollments(
            @RequestParam(required = false) Long courseId,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {

        fillPage(model, courseId, page);

        return "admin/enrollments";
    }

    @PostMapping("/admin/enrollments")
    public String grantAccess(
            @Valid @ModelAttribute("grantAccessForm") GrantAccessForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        if (form.getSourceType() == Enrollment.SourceType.CORPORATE
                && (form.getCompanyName() == null || form.getCompanyName().isBlank())) {

            result.rejectValue(
                    "companyName",
                    "company.required"
            );
        }

        if (!result.hasErrors()) {

            try {

                enrollmentService.grantManual(
                        form.getEmail(),
                        form.getCourseId(),
                        form.getDays(),
                        form.getSourceType(),
                        form.getCompanyName()
                );

            } catch (UsernameNotFoundException ex) {

                result.rejectValue(
                        "email",
                        "user.notFound"
                );

            } catch (IllegalArgumentException ex) {

                result.rejectValue(
                        "sourceType",
                        "source.invalid"
                );
            }
        }

        if (result.hasErrors()) {

            fillPage(model, null, 0);

            return "admin/enrollments";
        }

        redirectAttributes.addFlashAttribute(
                "grantSuccess",
                messages.getMessage("admin.enrollments.granted")
        );

        return "redirect:/admin/enrollments";
    }

    private void fillPage(
            Model model,
            Long courseId,
            int requestedPage
    ) {

        List<Course> courses =
                courseService.findAllForAdmin();

        model.addAttribute(
                "page",
                enrollmentService.findForAdmin(
                        courseId,
                        requestedPage
                )
        );

        model.addAttribute("courses", courses);
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("curators", userService.findCurators());

        model.addAttribute(
                "curators",
                userService.findCurators()
        );

        if (!model.containsAttribute("grantAccessForm")) {

            GrantAccessForm form = new GrantAccessForm();

            form.setSourceType(
                    Enrollment.SourceType.MANUAL
            );

            if (!courses.isEmpty()) {

                Course firstCourse = courses.get(0);

                form.setCourseId(firstCourse.getId());
                form.setDays(
                        firstCourse.getAccessDurationDays()
                );
            }

            model.addAttribute("grantAccessForm", form);
        }
    }

    @PostMapping("/admin/enrollments/{id}/toggle")
    public String toggleAccess(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {

        try {

            enrollmentService.toggleBlocked(id);

            redirectAttributes.addFlashAttribute(
                    "enrollmentSuccess",
                    messages.getMessage("admin.enrollments.toggled")
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "enrollmentError",
                    messages.getMessage("admin.enrollments.error.notFound")
            );

        } catch (IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "enrollmentError",
                    messages.getMessage("admin.enrollments.error.expired")
            );
        }

        return "redirect:/admin/enrollments";
    }

    @PostMapping("/admin/enrollments/{id}/curator")
    public String assignCurator(
            @PathVariable Long id,
            @RequestParam(required = false) Long curatorId,
            RedirectAttributes redirectAttributes
    ) {

        try {

            enrollmentService.assignCurator(id, curatorId);

            redirectAttributes.addFlashAttribute(
                    "enrollmentSuccess",
                    messages.getMessage(curatorId == null
                            ? "admin.enrollments.curatorRemoved"
                            : "admin.enrollments.curatorAssigned")
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "enrollmentError",
                    messages.getMessage("admin.enrollments.error.curator")
            );
        }

        return "redirect:/admin/enrollments";
    }
}

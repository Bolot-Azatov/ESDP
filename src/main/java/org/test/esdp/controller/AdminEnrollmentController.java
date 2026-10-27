package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;

@Controller
@RequiredArgsConstructor
public class AdminEnrollmentController {

    private final EnrollmentService enrollmentService;
    private final CourseService courseService;

    @GetMapping("/admin/enrollments")
    public String enrollments(
            @RequestParam(required = false) Long courseId,
            Model model
    ) {

        model.addAttribute(
                "enrollments",
                enrollmentService.findForAdmin(courseId)
        );

        model.addAttribute(
                "courses",
                courseService.findAllForAdmin()
        );

        model.addAttribute("selectedCourseId", courseId);

        return "admin/enrollments";
    }
}
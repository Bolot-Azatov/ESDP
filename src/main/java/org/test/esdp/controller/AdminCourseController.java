package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Course;
import org.test.esdp.service.AdminCourseService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminCourseController {

    private final AdminCourseService adminCourseService;

    @GetMapping("/admin/courses")
    public String courses(Model model) {
        List<Course> courses = adminCourseService.getAllCourses();
        model.addAttribute("courses", courses);
        return "admin/courses";
    }

    @PostMapping("/admin/courses/{id}/publish")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminCourseService.togglePublish(id);
        redirectAttributes.addFlashAttribute("courseMessage", "Статус публикации курса изменён");
        return "redirect:/admin/courses";
    }
}
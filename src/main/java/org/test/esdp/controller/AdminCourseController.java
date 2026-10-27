package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CourseForm;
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

    @GetMapping("/admin/courses/new")
    public String newCourse(Model model) {
        model.addAttribute("courseForm", new CourseForm());
        addFormData(model);
        return "admin/course-form";
    }

    @GetMapping("/admin/courses/{id}/edit")
    public String editCourse(@PathVariable Long id, Model model) {
        model.addAttribute("courseForm", adminCourseService.toForm(id));
        model.addAttribute("courseId", id);
        addFormData(model);
        return "admin/course-form";
    }

    @PostMapping("/admin/courses")
    public String createCourse(@Valid @ModelAttribute("courseForm") CourseForm courseForm,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "admin/course-form";
        }

        adminCourseService.create(courseForm);
        redirectAttributes.addFlashAttribute("courseMessage", "Курс сохранён");
        return "redirect:/admin/courses";
    }

    @PostMapping("/admin/courses/{id}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseForm") CourseForm courseForm,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courseId", id);
            addFormData(model);
            return "admin/course-form";
        }

        adminCourseService.update(id, courseForm);
        redirectAttributes.addFlashAttribute("courseMessage", "Курс сохранён");
        return "redirect:/admin/courses";
    }

    private void addFormData(Model model) {
        model.addAttribute("categories", adminCourseService.getCategories());
        model.addAttribute("currencies", adminCourseService.getCurrencies());
    }
}
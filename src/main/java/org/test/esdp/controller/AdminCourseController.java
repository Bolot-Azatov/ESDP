package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.AdminTranslationService;

@Controller
@RequiredArgsConstructor
public class AdminCourseController {

    private static final int PAGE_SIZE = 20;

    private final AdminCourseService adminCourseService;
    private final AdminTranslationService adminTranslationService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/courses")
    public String courses(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Course> coursesPage = adminCourseService.getCourses(page, PAGE_SIZE);
        model.addAttribute("page", coursesPage);
        model.addAttribute("courses", coursesPage.getContent());
        return "admin/courses";
    }

    @PostMapping("/admin/courses/{id}/publish")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminCourseService.togglePublish(id);
        redirectAttributes.addFlashAttribute("courseMessage", messages.getMessage("admin.courses.publishToggled"));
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
        addEditData(id, model);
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
        redirectAttributes.addFlashAttribute("courseMessage", messages.getMessage("admin.courses.saved"));
        return "redirect:/admin/courses";
    }

    @PostMapping("/admin/courses/{id}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("courseForm") CourseForm courseForm,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addEditData(id, model);
            addFormData(model);
            return "admin/course-form";
        }

        adminCourseService.update(id, courseForm);
        redirectAttributes.addFlashAttribute("versionMessage", messages.getMessage("admin.courses.saved"));
        return "redirect:/admin/courses/" + id + "/edit";
    }

    private void addEditData(Long courseId, Model model) {
        model.addAttribute("courseId", courseId);
        model.addAttribute("languages", ContentLanguage.translations());
        model.addAttribute("courseTranslationStatuses", adminTranslationService.getCourseStatuses(courseId));
    }

    private void addFormData(Model model) {
        model.addAttribute("categories", adminCourseService.getCategories());
        model.addAttribute("currencies", adminCourseService.getCurrencies());
    }
}
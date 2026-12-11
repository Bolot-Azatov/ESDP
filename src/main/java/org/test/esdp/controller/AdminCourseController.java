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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

@Controller
@RequiredArgsConstructor
public class AdminCourseController {

    private static final int PAGE_SIZE = 20;

    private final AdminCourseService adminCourseService;
    private final AdminTranslationService adminTranslationService;
    private final MessageSourceAccessor messages;
    private final FileStorageService fileStorageService;
    private final MarkdownService markdownService;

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
        CourseForm form = adminCourseService.toForm(id);
        form.setDescription(toEditorHtml(form.getDescription()));
        form.setCuratorInfo(toEditorHtml(form.getCuratorInfo()));
        form.setCertificateRules(toEditorHtml(form.getCertificateRules()));

        model.addAttribute("courseForm", form);
        addEditData(id, model);
        addFormData(model);
        return "admin/course-form";
    }

    @PostMapping("/admin/courses")
    public String createCourse(
            @Valid @ModelAttribute("courseForm") CourseForm courseForm,
            BindingResult bindingResult,
            @RequestParam(value = "coverFile", required = false)
            MultipartFile coverFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "admin/course-form";
        }

        try {
            if (coverFile != null && !coverFile.isEmpty()) {
                courseForm.setCoverUrl(
                        "/uploads/" + fileStorageService.save(coverFile, "covers")
                );
            }
        } catch (ResponseStatusException ex) {
            bindingResult.reject("upload", ex.getReason());
            addFormData(model);
            return "admin/course-form";
        }

        adminCourseService.create(courseForm);

        redirectAttributes.addFlashAttribute(
                "courseMessage",
                messages.getMessage("admin.courses.saved")
        );

        return "redirect:/admin/courses";
    }

    @PostMapping("/admin/courses/{id}")
    public String updateCourse(
            @PathVariable Long id,
            @Valid @ModelAttribute("courseForm") CourseForm courseForm,
            BindingResult bindingResult,
            @RequestParam(value = "coverFile", required = false)
            MultipartFile coverFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            addEditData(id, model);
            addFormData(model);
            return "admin/course-form";
        }

        boolean hasNewCover = coverFile != null && !coverFile.isEmpty();
        String oldCover = null;
        if (hasNewCover) {
            CourseForm current = adminCourseService.toForm(id);
            if (current != null) {
                oldCover = current.getCoverUrl();
            }
        }

        try {
            if (hasNewCover) {
                courseForm.setCoverUrl(
                        "/uploads/" + fileStorageService.save(coverFile, "covers")
                );
            } else if (courseForm.getCoverUrl() == null ||
                    courseForm.getCoverUrl().isBlank()) {
                courseForm.setCoverUrl(
                        adminCourseService.toForm(id).getCoverUrl()
                );
            }
        } catch (ResponseStatusException ex) {
            bindingResult.reject("upload", ex.getReason());
            addEditData(id, model);
            addFormData(model);
            return "admin/course-form";
        }

        adminCourseService.update(id, courseForm);

        if (hasNewCover) {
            fileStorageService.delete(oldCover);
        }

        redirectAttributes.addFlashAttribute(
                "versionMessage",
                messages.getMessage("admin.courses.saved")
        );

        return "redirect:/admin/courses/" + id + "/edit";
    }

    private String toEditorHtml(String value) {
        return (value == null || value.isBlank()) ? value : markdownService.toHtml(value);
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
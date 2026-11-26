package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CourseTranslationForm;
import org.test.esdp.dto.ItemTranslationForm;
import org.test.esdp.dto.ModuleTranslationForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.TranslationStatus;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.MarkdownService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AdminTranslationController {

    private final AdminTranslationService adminTranslationService;
    private final AdminModuleService adminModuleService;
    private final MessageSourceAccessor messages;
    private final MarkdownService markdownService;

    @GetMapping("/admin/courses/{id}/translations/{lang}")
    public String courseForm(@PathVariable Long id, @PathVariable String lang, Model model) {
        ContentLanguage language = language(lang);
        addCoursePage(id, language, model);

        CourseTranslationForm form = adminTranslationService.getCourseForm(id, language);
        form.setDescription(toEditorHtml(form.getDescription()));
        form.setCuratorInfo(toEditorHtml(form.getCuratorInfo()));
        form.setCertificateRules(toEditorHtml(form.getCertificateRules()));

        model.addAttribute("translationForm", form);
        return "admin/translation-form";
    }

    @PostMapping("/admin/courses/{id}/translations/{lang}")
    public String saveCourse(
            @PathVariable Long id,
            @PathVariable String lang,
            @Valid @ModelAttribute("translationForm") CourseTranslationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        ContentLanguage language = language(lang);
        if (result.hasErrors()) {
            addCoursePage(id, language, model);
            return "admin/translation-form";
        }
        TranslationStatus status = adminTranslationService.saveCourse(id, language, form);
        redirectAttributes.addFlashAttribute("versionMessage", savedMessage("course", adminModuleService.getCourse(id).getTitle(), language, status));
        return "redirect:/admin/courses/" + id + "/translations/" + language.getCode();
    }

    @PostMapping("/admin/courses/{id}/translations/{lang}/delete")
    public String deleteCourse(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteCourse(id, language);
        redirectAttributes.addFlashAttribute("versionMessage", deletedMessage("course", adminModuleService.getCourse(id).getTitle(), language));
        return "redirect:/admin/courses/" + id + "/translations/" + language.getCode();
    }

    @GetMapping("/admin/modules/{id}/translations/{lang}")
    public String moduleForm(@PathVariable Long id, @PathVariable String lang, Model model) {
        ContentLanguage language = language(lang);
        addModulePage(id, language, model);
        model.addAttribute("translationForm", adminTranslationService.getModuleForm(id, language));
        return "admin/translation-form";
    }

    @PostMapping("/admin/modules/{id}/translations/{lang}")
    public String saveModule(
            @PathVariable Long id,
            @PathVariable String lang,
            @Valid @ModelAttribute("translationForm") ModuleTranslationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        ContentLanguage language = language(lang);
        if (result.hasErrors()) {
            addModulePage(id, language, model);
            return "admin/translation-form";
        }
        TranslationStatus status = adminTranslationService.saveModule(id, language, form);
        Module module = adminModuleService.getModule(id);
        redirectAttributes.addFlashAttribute("versionMessage", savedMessage("module", module.getTitle(), language, status));
        return "redirect:/admin/modules/" + id + "/translations/" + language.getCode();
    }

    @PostMapping("/admin/modules/{id}/translations/{lang}/delete")
    public String deleteModule(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteModule(id, language);
        Module module = adminModuleService.getModule(id);
        redirectAttributes.addFlashAttribute("versionMessage",
                deletedMessage("module", module.getTitle(), language));
        return "redirect:/admin/modules/" + id + "/translations/" + language.getCode();
    }

    @GetMapping("/admin/items/{id}/translations/{lang}")
    public String itemForm(@PathVariable Long id, @PathVariable String lang, Model model) {
        ContentLanguage language = language(lang);
        addItemPage(id, language, model);

        ItemTranslationForm form = adminTranslationService.getItemForm(id, language);
        form.setContent(toEditorHtml(form.getContent()));

        model.addAttribute("translationForm", form);
        return "admin/translation-form";
    }

    @PostMapping("/admin/items/{id}/translations/{lang}")
    public String saveItem(
            @PathVariable Long id,
            @PathVariable String lang,
            @Valid @ModelAttribute("translationForm") ItemTranslationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        ContentLanguage language = language(lang);
        if (result.hasErrors()) {
            addItemPage(id, language, model);
            return "admin/translation-form";
        }
        TranslationStatus status = adminTranslationService.saveItem(id, language, form);
        ModuleItem item = adminModuleService.getItem(id);
        redirectAttributes.addFlashAttribute("versionMessage", savedMessage("item", item.getTitle(), language, status));
        return "redirect:/admin/items/" + id + "/translations/" + language.getCode();
    }

    @PostMapping("/admin/items/{id}/translations/{lang}/delete")
    public String deleteItem(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteItem(id, language);
        ModuleItem item = adminModuleService.getItem(id);
        redirectAttributes.addFlashAttribute("versionMessage",
                deletedMessage("item", item.getTitle(), language));
        return "redirect:/admin/items/" + id + "/translations/" + language.getCode();
    }

    @ModelAttribute("languages")
    public List<ContentLanguage> languages() {
        return ContentLanguage.translations();
    }

    private String toEditorHtml(String value) {
        return (value == null || value.isBlank()) ? value : markdownService.toHtml(value);
    }

    private ContentLanguage language(String code) {
        return ContentLanguage.of(code)
                .filter(language -> !language.isBase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Язык перевода не найден"));
    }

    private String savedMessage(String kind, String title, ContentLanguage language, TranslationStatus status) {
        String state = messages.getMessage("admin.translation.state." + kind + "." + status.name(),
                new Object[]{language.getLabel()});
        return messages.getMessage("admin.translation.saved." + kind, new Object[]{title, language.getLabel(), state});
    }

    private String deletedMessage(String kind, String title, ContentLanguage language) {
        return messages.getMessage("admin.translation.deleted." + kind, new Object[]{title, language.getLabel()});
    }

    private void addCoursePage(Long courseId, ContentLanguage language, Model model) {
        Course course = adminModuleService.getCourse(courseId);
        Map<String, String> originalHtml = new HashMap<>();
        originalHtml.put("description", markdownService.toHtml(course.getDescription()));
        originalHtml.put("curatorInfo", markdownService.toHtml(course.getCuratorInfo()));
        originalHtml.put("certificateRules", markdownService.toHtml(course.getCertificateRules()));

        model.addAttribute("kind", "course");
        model.addAttribute("course", course);
        model.addAttribute("originalHtml", originalHtml);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/courses/" + courseId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/courses/" + courseId + "/modules");
        model.addAttribute("editUrl", "/admin/courses/" + courseId + "/edit");
        model.addAttribute("statuses", adminTranslationService.getCourseStatuses(courseId));
    }

    private void addModulePage(Long moduleId, ContentLanguage language, Model model) {
        Module module = adminModuleService.getModule(moduleId);
        model.addAttribute("kind", "module");
        model.addAttribute("course", module.getCourse());
        model.addAttribute("module", module);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/modules/" + moduleId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/courses/" + module.getCourse().getId() + "/modules");
        model.addAttribute("editUrl", "/admin/modules/" + moduleId + "/edit");
        model.addAttribute("statuses",
                adminTranslationService.getModuleStatuses(module.getCourse().getId()).get(String.valueOf(moduleId)));
    }

    private void addItemPage(Long itemId, ContentLanguage language, Model model) {
        ModuleItem item = adminModuleService.getItem(itemId);
        Map<String, String> originalHtml = new HashMap<>();
        originalHtml.put("content", markdownService.toHtml(item.getContent()));

        model.addAttribute("kind", "item");
        model.addAttribute("course", item.getModule().getCourse());
        model.addAttribute("module", item.getModule());
        model.addAttribute("item", item);
        model.addAttribute("originalHtml", originalHtml);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/items/" + itemId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/modules/" + item.getModule().getId() + "/items");
        model.addAttribute("editUrl", "/admin/items/" + itemId + "/edit");
        model.addAttribute("statuses",
                adminTranslationService.getItemStatuses(item.getModule().getId()).get(String.valueOf(itemId)));
    }
}
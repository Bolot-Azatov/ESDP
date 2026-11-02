package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminTranslationController {

    private final AdminTranslationService adminTranslationService;
    private final AdminModuleService adminModuleService;

    @GetMapping("/admin/courses/{id}/translations/{lang}")
    public String courseForm(@PathVariable Long id, @PathVariable String lang, Model model) {
        ContentLanguage language = language(lang);
        addCoursePage(id, language, model);
        model.addAttribute("translationForm", adminTranslationService.getCourseForm(id, language));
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
        redirectAttributes.addFlashAttribute("moduleMessage", savedMessage("Перевод курса", language, status));
        return "redirect:/admin/courses/" + id + "/modules";
    }

    @PostMapping("/admin/courses/{id}/translations/{lang}/delete")
    public String deleteCourse(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteCourse(id, language);
        redirectAttributes.addFlashAttribute("moduleMessage", "Перевод курса (" + language.getLabel() + ") удалён");
        return "redirect:/admin/courses/" + id + "/modules";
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
        redirectAttributes.addFlashAttribute("moduleMessage", savedMessage("Перевод модуля «" + module.getTitle() + "»", language, status));
        return "redirect:/admin/courses/" + module.getCourse().getId() + "/modules";
    }

    @PostMapping("/admin/modules/{id}/translations/{lang}/delete")
    public String deleteModule(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteModule(id, language);
        Module module = adminModuleService.getModule(id);
        redirectAttributes.addFlashAttribute("moduleMessage",
                "Перевод модуля «" + module.getTitle() + "» (" + language.getLabel() + ") удалён");
        return "redirect:/admin/courses/" + module.getCourse().getId() + "/modules";
    }

    @GetMapping("/admin/items/{id}/translations/{lang}")
    public String itemForm(@PathVariable Long id, @PathVariable String lang, Model model) {
        ContentLanguage language = language(lang);
        addItemPage(id, language, model);
        model.addAttribute("translationForm", adminTranslationService.getItemForm(id, language));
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
        redirectAttributes.addFlashAttribute("itemMessage", savedMessage("Перевод элемента «" + item.getTitle() + "»", language, status));
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    @PostMapping("/admin/items/{id}/translations/{lang}/delete")
    public String deleteItem(@PathVariable Long id, @PathVariable String lang, RedirectAttributes redirectAttributes) {
        ContentLanguage language = language(lang);
        adminTranslationService.deleteItem(id, language);
        ModuleItem item = adminModuleService.getItem(id);
        redirectAttributes.addFlashAttribute("itemMessage",
                "Перевод элемента «" + item.getTitle() + "» (" + language.getLabel() + ") удалён");
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    @ModelAttribute("languages")
    public List<ContentLanguage> languages() {
        return ContentLanguage.translations();
    }

    private ContentLanguage language(String code) {
        return ContentLanguage.of(code)
                .filter(language -> !language.isBase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Язык перевода не найден"));
    }

    private String savedMessage(String what, ContentLanguage language, TranslationStatus status) {
        String state = switch (status) {
            case READY -> "заполнен полностью, ученики видят его на языке «" + language.getLabel() + "»";
            case PARTIAL -> "заполнен не полностью, пока ученики видят русскую версию";
            case NONE -> "пустой, ученики видят русскую версию";
        };
        return what + " (" + language.getLabel() + ") сохранён: " + state;
    }

    private void addCoursePage(Long courseId, ContentLanguage language, Model model) {
        Course course = adminModuleService.getCourse(courseId);
        model.addAttribute("kind", "course");
        model.addAttribute("course", course);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/courses/" + courseId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/courses/" + courseId + "/modules");
    }

    private void addModulePage(Long moduleId, ContentLanguage language, Model model) {
        Module module = adminModuleService.getModule(moduleId);
        model.addAttribute("kind", "module");
        model.addAttribute("course", module.getCourse());
        model.addAttribute("module", module);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/modules/" + moduleId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/courses/" + module.getCourse().getId() + "/modules");
    }

    private void addItemPage(Long itemId, ContentLanguage language, Model model) {
        ModuleItem item = adminModuleService.getItem(itemId);
        model.addAttribute("kind", "item");
        model.addAttribute("course", item.getModule().getCourse());
        model.addAttribute("module", item.getModule());
        model.addAttribute("item", item);
        model.addAttribute("language", language);
        model.addAttribute("action", "/admin/items/" + itemId + "/translations/" + language.getCode());
        model.addAttribute("backUrl", "/admin/modules/" + item.getModule().getId() + "/items");
    }
}

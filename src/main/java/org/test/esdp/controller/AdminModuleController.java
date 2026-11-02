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
import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.AdminTranslationService;

@Controller
@RequiredArgsConstructor
public class AdminModuleController {

    private final AdminModuleService adminModuleService;
    private final AdminTranslationService adminTranslationService;

    @GetMapping("/admin/courses/{courseId}/modules")
    public String modules(@PathVariable Long courseId, Model model) {
        addModulesPage(courseId, model);
        ModuleForm moduleForm = new ModuleForm();
        moduleForm.setOrderIndex(adminModuleService.nextModuleNumber(courseId));
        model.addAttribute("moduleForm", moduleForm);
        return "admin/modules";
    }

    @PostMapping("/admin/courses/{courseId}/modules")
    public String createModule(
            @PathVariable Long courseId,
            @Valid @ModelAttribute("moduleForm") ModuleForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            addModulesPage(courseId, model);
            return "admin/modules";
        }
        Module module = adminModuleService.createModule(courseId, form);
        redirectAttributes.addFlashAttribute("moduleMessage", "Модуль «" + module.getTitle() + "» добавлен");
        return "redirect:/admin/courses/" + courseId + "/modules";
    }

    @GetMapping("/admin/modules/{id}/edit")
    public String editModule(@PathVariable Long id, Model model) {
        model.addAttribute("module", adminModuleService.getModule(id));
        model.addAttribute("moduleForm", adminModuleService.toModuleForm(id));
        return "admin/module-form";
    }

    @PostMapping("/admin/modules/{id}")
    public String updateModule(
            @PathVariable Long id,
            @Valid @ModelAttribute("moduleForm") ModuleForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("module", adminModuleService.getModule(id));
            return "admin/module-form";
        }
        Module module = adminModuleService.updateModule(id, form);
        redirectAttributes.addFlashAttribute("moduleMessage", "Модуль «" + module.getTitle() + "» сохранён");
        return "redirect:/admin/courses/" + module.getCourse().getId() + "/modules";
    }

    @PostMapping("/admin/modules/{id}/toggle")
    public String toggleModule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Module module = adminModuleService.toggleModule(id);
        String state = module.getIsActive() ? "включён" : "выключен и скрыт со страницы курса";
        redirectAttributes.addFlashAttribute("moduleMessage", "Модуль «" + module.getTitle() + "» " + state);
        return "redirect:/admin/courses/" + module.getCourse().getId() + "/modules";
    }

    @GetMapping("/admin/modules/{moduleId}/items")
    public String items(@PathVariable Long moduleId, Model model) {
        model.addAttribute("module", adminModuleService.getModule(moduleId));
        model.addAttribute("items", adminModuleService.getItems(moduleId));
        model.addAttribute("languages", ContentLanguage.translations());
        model.addAttribute("translationStatuses", adminTranslationService.getItemStatuses(moduleId));
        return "admin/items";
    }

    @PostMapping("/admin/items/{id}/toggle")
    public String toggleItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ModuleItem item = adminModuleService.toggleItem(id);
        String state = item.getIsActive() ? "включён" : "выключен и скрыт из урока";
        redirectAttributes.addFlashAttribute("itemMessage", "Элемент «" + item.getTitle() + "» " + state);
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    @GetMapping("/admin/modules/{moduleId}/items/new")
    public String newItem(@PathVariable Long moduleId, Model model) {
        ModuleItemForm itemForm = new ModuleItemForm();
        itemForm.setOrderIndex(adminModuleService.nextItemNumber(moduleId));
        itemForm.setIsMandatory(true);
        itemForm.setIsActive(true);
        addItemFormPage(adminModuleService.getModule(moduleId), null, model);
        model.addAttribute("itemForm", itemForm);
        return "admin/item-form";
    }

    @PostMapping("/admin/modules/{moduleId}/items")
    public String createItem(
            @PathVariable Long moduleId,
            @Valid @ModelAttribute("itemForm") ModuleItemForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            addItemFormPage(adminModuleService.getModule(moduleId), null, model);
            return "admin/item-form";
        }
        ModuleItem item = adminModuleService.createItem(moduleId, form);
        redirectAttributes.addFlashAttribute("itemMessage", "Элемент «" + item.getTitle() + "» добавлен");
        return "redirect:/admin/modules/" + moduleId + "/items";
    }

    @GetMapping("/admin/items/{id}/edit")
    public String editItem(@PathVariable Long id, Model model) {
        ModuleItem item = adminModuleService.getItem(id);
        addItemFormPage(item.getModule(), item, model);
        model.addAttribute("itemForm", adminModuleService.toItemForm(id));
        return "admin/item-form";
    }

    @PostMapping("/admin/items/{id}")
    public String updateItem(
            @PathVariable Long id,
            @Valid @ModelAttribute("itemForm") ModuleItemForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            ModuleItem item = adminModuleService.getItem(id);
            addItemFormPage(item.getModule(), item, model);
            return "admin/item-form";
        }
        ModuleItem item = adminModuleService.updateItem(id, form);
        redirectAttributes.addFlashAttribute("itemMessage", "Элемент «" + item.getTitle() + "» сохранён");
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    private void addItemFormPage(Module module, ModuleItem item, Model model) {
        model.addAttribute("module", module);
        if (item != null) {
            model.addAttribute("item", item);
        }
        model.addAttribute("itemTypes", ModuleItem.ItemType.values());
    }

    private void addModulesPage(Long courseId, Model model) {
        model.addAttribute("course", adminModuleService.getCourse(courseId));
        model.addAttribute("modules", adminModuleService.getModules(courseId));
        model.addAttribute("languages", ContentLanguage.translations());
        model.addAttribute("courseTranslationStatuses", adminTranslationService.getCourseStatuses(courseId));
        model.addAttribute("translationStatuses", adminTranslationService.getModuleStatuses(courseId));
    }
}

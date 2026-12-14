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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.DiagnosticOptionForm;
import org.test.esdp.dto.DiagnosticQuestionForm;
import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.service.AdminModuleService;
import org.test.esdp.service.AdminTranslationService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

import java.util.List;
import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class AdminModuleController {

    private static final int DIAGNOSTIC_QUESTION_MAX_LENGTH = 2000;
    private static final int DIAGNOSTIC_OPTION_MAX_LENGTH = 500;
    private static final int DIAGNOSTIC_SCORE_MAX = 100;

    private final AdminModuleService adminModuleService;
    private final AdminTranslationService adminTranslationService;
    private final MessageSourceAccessor messages;
    private final FileStorageService fileStorageService;
    private final MarkdownService markdownService;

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
        redirectAttributes.addFlashAttribute("moduleMessage", messages.getMessage("admin.modules.added", new Object[]{module.getTitle()}));
        return "redirect:/admin/courses/" + courseId + "/modules";
    }

    @GetMapping("/admin/modules/{id}/edit")
    public String editModule(@PathVariable Long id, Model model) {
        addModuleFormPage(id, model);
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
            addModuleFormPage(id, model);
            return "admin/module-form";
        }
        Module module = adminModuleService.updateModule(id, form);
        redirectAttributes.addFlashAttribute("versionMessage", messages.getMessage("admin.modules.saved", new Object[]{module.getTitle()}));
        return "redirect:/admin/modules/" + id + "/edit";
    }

    @PostMapping("/admin/modules/{id}/toggle")
    public String toggleModule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Module module = adminModuleService.toggleModule(id);
        String code = module.getIsActive() ? "admin.modules.enabled" : "admin.modules.disabled";
        redirectAttributes.addFlashAttribute("moduleMessage", messages.getMessage(code, new Object[]{module.getTitle()}));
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
        String code = item.getIsActive() ? "admin.items.enabled" : "admin.items.disabled";
        redirectAttributes.addFlashAttribute("itemMessage", messages.getMessage(code, new Object[]{item.getTitle()}));
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    @GetMapping("/admin/modules/{moduleId}/items/new")
    public String newItem(@PathVariable Long moduleId, Model model) {
        ModuleItemForm itemForm = new ModuleItemForm();
        itemForm.setOrderIndex(adminModuleService.nextItemNumber(moduleId));
        itemForm.setIsMandatory(true);
        itemForm.setIsActive(true);
        itemForm.setRitualFrequencyPerWeek(7);
        addItemFormPage(adminModuleService.getModule(moduleId), null, model);
        model.addAttribute("itemForm", itemForm);
        return "admin/item-form";
    }

    @PostMapping("/admin/modules/{moduleId}/items")
    public String createItem(
            @PathVariable Long moduleId,
            @Valid @ModelAttribute("itemForm") ModuleItemForm form,
            BindingResult result,
            @RequestParam(value = "pdfFile", required = false)
            MultipartFile pdfFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        checkDiagnosticQuestions(form, result);

        if (result.hasErrors()) {
            addItemFormPage(
                    adminModuleService.getModule(moduleId),
                    null,
                    model
            );
            return "admin/item-form";
        }

        if (!savePdf(form, pdfFile, result)) {
            addItemFormPage(
                    adminModuleService.getModule(moduleId),
                    null,
                    model
            );
            return "admin/item-form";
        }

        ModuleItem item = adminModuleService.createItem(moduleId, form);

        redirectAttributes.addFlashAttribute(
                "itemMessage",
                messages.getMessage(
                        "admin.items.added",
                        new Object[]{item.getTitle()}
                )
        );

        return "redirect:/admin/modules/" + moduleId + "/items";
    }

    @GetMapping("/admin/items/{id}/edit")
    public String editItem(@PathVariable Long id, Model model) {
        ModuleItem item = adminModuleService.getItem(id);
        ModuleItemForm form = adminModuleService.toItemForm(id);
        form.setContent(toEditorHtml(form.getContent()));
        form.setRitualInstructions(toEditorHtml(form.getRitualInstructions()));

        addItemFormPage(item.getModule(), item, model);
        model.addAttribute("itemForm", form);
        return "admin/item-form";
    }

    @PostMapping("/admin/items/{id}")
    public String updateItem(
            @PathVariable Long id,
            @Valid @ModelAttribute("itemForm") ModuleItemForm form,
            BindingResult result,
            @RequestParam(value = "pdfFile", required = false)
            MultipartFile pdfFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        checkDiagnosticQuestions(form, result);

        if (result.hasErrors()) {
            ModuleItem item = adminModuleService.getItem(id);
            addItemFormPage(item.getModule(), item, model);
            return "admin/item-form";
        }

        boolean hasNewPdf = pdfFile != null && !pdfFile.isEmpty();
        String oldPdf = null;
        if (hasNewPdf) {
            oldPdf = adminModuleService.getItem(id).getAttachmentUrl();
        }

        if (!savePdf(form, pdfFile, result)) {
            ModuleItem item = adminModuleService.getItem(id);
            addItemFormPage(item.getModule(), item, model);
            return "admin/item-form";
        }

        Long previousModuleId = adminModuleService.getItem(id).getModule().getId();
        ModuleItem item;
        try {
            item = adminModuleService.updateItem(id, form);
        } catch (IllegalArgumentException ex) {
            if (hasNewPdf) {
                fileStorageService.delete(form.getAttachmentUrl());
            }
            result.rejectValue("moduleId", "admin.itemForm.moduleInvalid");
            ModuleItem currentItem = adminModuleService.getItem(id);
            addItemFormPage(currentItem.getModule(), currentItem, model);
            return "admin/item-form";
        }

        if (hasNewPdf) {
            fileStorageService.delete(oldPdf);
        }

        if (!Objects.equals(previousModuleId, item.getModule().getId())) {
            redirectAttributes.addFlashAttribute("versionMessage",
                    messages.getMessage("admin.items.moved", new Object[]{item.getModule().getTitle()}));
        } else {
            redirectAttributes.addFlashAttribute("versionMessage",
                    messages.getMessage("admin.items.saved", new Object[]{item.getTitle()}));
        }
        return "redirect:/admin/items/" + id + "/edit";
    }

    @PostMapping("/admin/modules/{id}/move")
    public String moveModule(
            @PathVariable Long id,
            @RequestParam String direction,
            RedirectAttributes redirectAttributes
    ) {
        boolean up = parseDirection(direction);
        Module module = adminModuleService.moveModule(id, up);
        redirectAttributes.addFlashAttribute("moduleMessage", messages.getMessage("admin.orderChanged"));
        return "redirect:/admin/courses/" + module.getCourse().getId() + "/modules";
    }

    @PostMapping("/admin/items/{id}/move")
    public String moveItem(
            @PathVariable Long id,
            @RequestParam String direction,
            RedirectAttributes redirectAttributes
    ) {
        boolean up = parseDirection(direction);
        ModuleItem item = adminModuleService.moveItem(id, up);
        redirectAttributes.addFlashAttribute("itemMessage", messages.getMessage("admin.orderChanged"));
        return "redirect:/admin/modules/" + item.getModule().getId() + "/items";
    }

    private boolean parseDirection(String direction) {
        if ("up".equalsIgnoreCase(direction)) {
            return true;
        }
        if ("down".equalsIgnoreCase(direction)) {
            return false;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректное направление");
    }

    private String toEditorHtml(String value) {
        return (value == null || value.isBlank()) ? value : markdownService.toHtml(value);
    }

    private boolean savePdf(
            ModuleItemForm form,
            MultipartFile file,
            BindingResult result
    ) {
        if (file == null || file.isEmpty()) {
            return true;
        }

        if (form.getItemType() != ModuleItem.ItemType.MATERIAL_PDF) {
            result.reject(
                    "upload",
                    messages.getMessage("admin.upload.pdfOnlyMaterial")
            );
            return false;
        }

        try {
            form.setAttachmentUrl(
                    fileStorageService.save(file, "materials")
            );
            return true;

        } catch (ResponseStatusException ex) {
            result.reject("upload", ex.getReason());
            return false;
        }
    }

    private void checkDiagnosticQuestions(ModuleItemForm form, BindingResult result) {
        if (form.getItemType() != ModuleItem.ItemType.DIAGNOSTIC || form.getDiagnosticQuestions() == null) {
            return;
        }

        List<DiagnosticQuestionForm> questions = form.getDiagnosticQuestions();
        for (int i = 0; i < questions.size(); i++) {
            DiagnosticQuestionForm question = questions.get(i);
            if (question == null) {
                continue;
            }

            String path = "diagnosticQuestions[" + i + "]";
            if (question.getText() == null || question.getText().isBlank()
                    || question.getText().trim().length() > DIAGNOSTIC_QUESTION_MAX_LENGTH) {
                result.rejectValue(path + ".text", "admin.diagnostic.validation.question");
            }

            List<DiagnosticOptionForm> options = question.getOptions().stream().filter(Objects::nonNull).toList();
            if (options.size() < 2) {
                result.rejectValue(path + ".options", "admin.diagnostic.validation.options");
            } else if (options.stream().anyMatch(option -> !isValidOption(option))) {
                result.rejectValue(path + ".options", "admin.diagnostic.validation.option");
            }
        }
    }

    private boolean isValidOption(DiagnosticOptionForm option) {
        return option.getText() != null && !option.getText().isBlank()
                && option.getText().trim().length() <= DIAGNOSTIC_OPTION_MAX_LENGTH
                && option.getScore() != null && option.getScore() >= 0 && option.getScore() <= DIAGNOSTIC_SCORE_MAX;
    }

    private void addItemFormPage(Module module, ModuleItem item, Model model) {
        model.addAttribute("module", module);
        if (item != null) {
            model.addAttribute("item", item);
            model.addAttribute("modules", adminModuleService.getModules(module.getCourse().getId()));
            model.addAttribute("languages", ContentLanguage.translations());
            model.addAttribute("translationStatuses",
                    adminTranslationService.getItemStatuses(module.getId()).get(String.valueOf(item.getId())));
        }
        model.addAttribute("itemTypes", ModuleItem.ItemType.values());
    }

    private void addModuleFormPage(Long moduleId, Model model) {
        Module module = adminModuleService.getModule(moduleId);
        model.addAttribute("module", module);
        model.addAttribute("languages", ContentLanguage.translations());
        model.addAttribute("translationStatuses",
                adminTranslationService.getModuleStatuses(module.getCourse().getId()).get(String.valueOf(moduleId)));
    }

    private void addModulesPage(Long courseId, Model model) {
        model.addAttribute("course", adminModuleService.getCourse(courseId));
        model.addAttribute("modules", adminModuleService.getModules(courseId));
        model.addAttribute("languages", ContentLanguage.translations());
        model.addAttribute("courseTranslationStatuses", adminTranslationService.getCourseStatuses(courseId));
        model.addAttribute("translationStatuses", adminTranslationService.getModuleStatuses(courseId));
    }


}
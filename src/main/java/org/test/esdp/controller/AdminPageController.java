package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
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
import org.test.esdp.dto.SitePageForm;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.SitePageService;

@Controller
@RequiredArgsConstructor
public class AdminPageController {

    private final SitePageService sitePageService;
    private final FileStorageService fileStorageService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/pages")
    public String pages(Model model) {
        model.addAttribute("pages", sitePageService.findAll());
        return "admin/pages";
    }

    @GetMapping("/admin/pages/{slug}")
    public String edit(
            @PathVariable String slug,
            @RequestParam(defaultValue = "ru") String lang,
            Model model
    ) {
        ContentLanguage language = ContentLanguage.of(lang).orElse(ContentLanguage.BASE);
        model.addAttribute("pageForm", sitePageService.getForm(slug, language));
        fillForm(model, slug, language);
        return "admin/page-form";
    }

    @PostMapping("/admin/pages/{slug}")
    public String save(
            @PathVariable String slug,
            @RequestParam(defaultValue = "ru") String lang,
            @Valid @ModelAttribute("pageForm") SitePageForm form,
            BindingResult result,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        ContentLanguage language = ContentLanguage.of(lang).orElse(ContentLanguage.BASE);
        if (result.hasErrors()) {
            fillForm(model, slug, language);
            return "admin/page-form";
        }

        boolean hasNewPhoto = photoFile != null && !photoFile.isEmpty();
        String oldPhoto = null;
        form.setImageUrl(null);
        if (hasNewPhoto) {
            oldPhoto = sitePageService.getForm(slug, language).getImageUrl();
            try {
                form.setImageUrl("/uploads/" + fileStorageService.save(photoFile, "covers"));
            } catch (ResponseStatusException ex) {
                result.reject("upload", ex.getReason());
                fillForm(model, slug, language);
                return "admin/page-form";
            }
        }

        try {
            sitePageService.save(slug, language, form);
        } catch (RuntimeException ex) {
            if (hasNewPhoto) {
                fileStorageService.delete(form.getImageUrl());
            }
            throw ex;
        }

        if (hasNewPhoto && oldPhoto != null) {
            fileStorageService.delete(oldPhoto);
        }
        redirectAttributes.addFlashAttribute("pageSuccess", messages.getMessage("admin.pages.saved"));
        return "redirect:/admin/pages/" + slug + "?lang=" + language.getCode();
    }

    private void fillForm(Model model, String slug, ContentLanguage language) {
        model.addAttribute("slug", slug);
        model.addAttribute("pageLang", language.getCode());
        model.addAttribute("pageLanguages", ContentLanguage.values());
    }
}

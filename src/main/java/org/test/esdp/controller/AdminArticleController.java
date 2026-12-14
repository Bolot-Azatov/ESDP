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
import org.test.esdp.dto.ArticleForm;
import org.test.esdp.model.Article;
import org.test.esdp.service.ArticleService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

@Controller
@RequiredArgsConstructor
public class AdminArticleController {

    private static final int PAGE_SIZE = 20;

    private final ArticleService articleService;
    private final MessageSourceAccessor messages;
    private final FileStorageService fileStorageService;
    private final MarkdownService markdownService;

    @GetMapping("/admin/articles")
    public String articles(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Article> articlesPage = articleService.getArticles(page, PAGE_SIZE);
        model.addAttribute("page", articlesPage);
        model.addAttribute("articles", articlesPage.getContent());
        return "admin/articles";
    }

    @PostMapping("/admin/articles/{id}/publish")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        articleService.togglePublish(id);
        redirectAttributes.addFlashAttribute("articleMessage", messages.getMessage("admin.articles.publishToggled"));
        return "redirect:/admin/articles";
    }

    @GetMapping("/admin/articles/new")
    public String newArticle(Model model) {
        model.addAttribute("articleForm", new ArticleForm());
        return "admin/article-form";
    }

    @GetMapping("/admin/articles/{id}/edit")
    public String editArticle(@PathVariable Long id, Model model) {
        ArticleForm form = articleService.toForm(id);
        form.setContent(toEditorHtml(form.getContent()));
        model.addAttribute("articleForm", form);
        model.addAttribute("articleId", id);
        return "admin/article-form";
    }

    @PostMapping("/admin/articles")
    public String createArticle(@Valid @ModelAttribute("articleForm") ArticleForm articleForm,
                                BindingResult bindingResult,
                                @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/article-form";
        }

        try {
            if (coverFile != null && !coverFile.isEmpty()) {
                articleForm.setCoverUrl("/uploads/" + fileStorageService.save(coverFile, "covers"));
            }
        } catch (ResponseStatusException ex) {
            bindingResult.reject("upload", ex.getReason());
            return "admin/article-form";
        }

        articleService.create(articleForm);
        redirectAttributes.addFlashAttribute("articleMessage", messages.getMessage("admin.articles.saved"));
        return "redirect:/admin/articles";
    }

    @PostMapping("/admin/articles/{id}")
    public String updateArticle(@PathVariable Long id,
                                @Valid @ModelAttribute("articleForm") ArticleForm articleForm,
                                BindingResult bindingResult,
                                @RequestParam(value = "coverFile", required = false) MultipartFile coverFile,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("articleId", id);
            return "admin/article-form";
        }

        boolean hasNewCover = coverFile != null && !coverFile.isEmpty();
        String oldCover = null;
        if (hasNewCover) {
            ArticleForm current = articleService.toForm(id);
            if (current != null) {
                oldCover = current.getCoverUrl();
            }
        }

        try {
            if (hasNewCover) {
                articleForm.setCoverUrl("/uploads/" + fileStorageService.save(coverFile, "covers"));
            } else if (articleForm.getCoverUrl() == null || articleForm.getCoverUrl().isBlank()) {
                articleForm.setCoverUrl(articleService.toForm(id).getCoverUrl());
            }
        } catch (ResponseStatusException ex) {
            bindingResult.reject("upload", ex.getReason());
            model.addAttribute("articleId", id);
            return "admin/article-form";
        }

        articleService.update(id, articleForm);

        if (hasNewCover) {
            fileStorageService.delete(oldCover);
        }
        redirectAttributes.addFlashAttribute("articleMessage", messages.getMessage("admin.articles.saved"));
        return "redirect:/admin/articles";
    }

    @ModelAttribute("rubrics")
    public Article.Rubric[] rubrics() {
        return Article.Rubric.values();
    }


    

    private String toEditorHtml(String value) {
        return (value == null || value.isBlank()) ? value : markdownService.toHtml(value);
    }
}

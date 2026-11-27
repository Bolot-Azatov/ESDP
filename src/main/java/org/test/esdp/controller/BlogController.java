package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import org.test.esdp.model.Article;
import org.test.esdp.service.ArticleService;
import org.test.esdp.service.MarkdownService;

import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class BlogController {

    private final ArticleService articleService;
    private final MarkdownService markdownService;

    @GetMapping("/blog")
    public String blog(
            @RequestParam(required = false) String rubric,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Article.Rubric selectedRubric = parseRubric(rubric);
        Page<Article> articlesPage = selectedRubric == null
                ? articleService.findPublishedPage(page)
                : articleService.findPublishedPage(selectedRubric, page);

        model.addAttribute("page", articlesPage);
        model.addAttribute("rubrics", Article.Rubric.values());
        model.addAttribute("selectedRubric", selectedRubric != null ? selectedRubric.name() : "");
        return "blog";
    }

    @GetMapping("/blog/{id}")
    public String article(@PathVariable Long id, Model model) {
        Article article = articleService.getPublished(id);

        String shareUrl = ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQuery(null)
                .build()
                .toUriString();
        String telegramShareUrl = UriComponentsBuilder.fromUriString("https://t.me/share/url")
                .queryParam("url", shareUrl)
                .queryParam("text", article.getTitle())
                .build()
                .encode()
                .toUriString();
        String whatsappShareUrl = UriComponentsBuilder.fromUriString("https://wa.me/")
                .queryParam("text", article.getTitle() + " " + shareUrl)
                .build()
                .encode()
                .toUriString();

        model.addAttribute("article", article);
        model.addAttribute("contentHtml", markdownService.toHtml(article.getContent()));
        model.addAttribute("related", articleService.getRelated(id));
        model.addAttribute("shareUrl", shareUrl);
        model.addAttribute("telegramShareUrl", telegramShareUrl);
        model.addAttribute("whatsappShareUrl", whatsappShareUrl);
        return "article";
    }

    private Article.Rubric parseRubric(String rubric) {
        if (rubric == null || rubric.isBlank()) {
            return null;
        }
        try {
            return Article.Rubric.valueOf(rubric.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
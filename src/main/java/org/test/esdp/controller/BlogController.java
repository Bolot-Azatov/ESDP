package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.Article;
import org.test.esdp.service.ArticleService;
import org.test.esdp.service.MarkdownService;

@Controller
@RequiredArgsConstructor
public class BlogController {

    private final ArticleService articleService;
    private final MarkdownService markdownService;

    @GetMapping("/blog")
    public String blog(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", articleService.findPublishedPage(page));
        return "blog";
    }

    @GetMapping("/blog/{id}")
    public String article(@PathVariable Long id, Model model) {
        Article article = articleService.getPublished(id);
        model.addAttribute("article", article);
        model.addAttribute("contentHtml", markdownService.toHtml(article.getContent()));
        model.addAttribute("related", articleService.getRelated(id));
        return "article";
    }
}

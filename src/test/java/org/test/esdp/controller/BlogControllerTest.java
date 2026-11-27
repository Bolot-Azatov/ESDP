package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Article;
import org.test.esdp.service.ArticleService;
import org.test.esdp.service.MarkdownService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = BlogController.class)
class BlogControllerTest extends ControllerTestBase {

    @MockitoBean
    private ArticleService articleService;
    @MockitoBean
    private MarkdownService markdownService;

    @Test
    void blogShowsPublishedArticles() throws Exception {
        Page<Article> page = new PageImpl<>(List.of(Article.builder().title("Сон и мозг").build()));
        when(articleService.findPublishedPage(1)).thenReturn(page);

        mockMvc.perform(get("/blog").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("blog"))
                .andExpect(model().attribute("page", page));
    }

    @Test
    void articleIsShownAsHtml() throws Exception {
        Article article = Article.builder().title("Сон и мозг").content("# Заголовок").build();
        when(articleService.getPublished(3L)).thenReturn(article);
        when(markdownService.toHtml("# Заголовок")).thenReturn("<h1>Заголовок</h1>");
        List<Article> related = List.of(Article.builder().title("Стресс").build());
        when(articleService.getRelated(3L)).thenReturn(related);

        mockMvc.perform(get("/blog/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("article"))
                .andExpect(model().attribute("article", article))
                .andExpect(model().attribute("contentHtml", "<h1>Заголовок</h1>"))
                .andExpect(model().attribute("related", related));
    }

    @Test
    void unpublishedArticleGets404() throws Exception {
        when(articleService.getPublished(4L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/blog/4"))
                .andExpect(status().isNotFound());
    }

    @Test
    void blogFiltersByRubric() throws Exception {
        Page<Article> page = new PageImpl<>(List.of(Article.builder().title("О сне").rubric(Article.Rubric.SLEEP).build()));
        when(articleService.findPublishedPage(Article.Rubric.SLEEP, 1)).thenReturn(page);

        mockMvc.perform(get("/blog").param("rubric", "sleep").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("blog"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("selectedRubric", "SLEEP"))
                .andExpect(model().attribute("rubrics", Article.Rubric.values()));
    }

    @Test
    void unknownRubricShowsAllArticles() throws Exception {
        Page<Article> page = new PageImpl<>(List.of());
        when(articleService.findPublishedPage(0)).thenReturn(page);

        mockMvc.perform(get("/blog").param("rubric", "WRONG"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedRubric", ""));
    }

    @Test
    void articleHasShareLinks() throws Exception {
        Article article = Article.builder().title("Сон и мозг").rubric(Article.Rubric.SLEEP).content("Текст").build();
        when(articleService.getPublished(3L)).thenReturn(article);
        when(markdownService.toHtml("Текст")).thenReturn("<p>Текст</p>");

        mockMvc.perform(get("/blog/3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("shareUrl", "http://localhost/blog/3"))
                .andExpect(model().attribute("telegramShareUrl", containsString("https://t.me/share/url")))
                .andExpect(model().attribute("telegramShareUrl", containsString("http://localhost/blog/3")))
                .andExpect(model().attribute("whatsappShareUrl", containsString("https://wa.me/")));
    }
}

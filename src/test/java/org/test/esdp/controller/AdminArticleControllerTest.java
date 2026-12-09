package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.ArticleForm;
import org.test.esdp.model.Article;
import org.test.esdp.service.ArticleService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AdminArticleController.class)
class AdminArticleControllerTest extends ControllerTestBase {

    @MockitoBean
    private ArticleService articleService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private FileStorageService fileStorageService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/admin/articles"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/articles").with(csrf()).param("title", "x").param("content", "y"))
                .andExpect(status().isForbidden());

        verify(articleService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void articlesArePaged() throws Exception {
        Article article = Article.builder().title("Сон").build();
        Page<Article> page = new PageImpl<>(List.of(article));
        when(articleService.getArticles(1, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/articles").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/articles"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("articles", List.of(article)));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void publishIsToggled() throws Exception {
        mockMvc.perform(post("/admin/articles/4/publish").with(csrf()))
                .andExpect(redirectedUrl("/admin/articles"))
                .andExpect(flash().attributeExists("articleMessage"));

        verify(articleService).togglePublish(4L);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void newArticleFormIsEmpty() throws Exception {
        mockMvc.perform(get("/admin/articles/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article-form"))
                .andExpect(model().attributeExists("articleForm"))
                .andExpect(model().attributeDoesNotExist("articleId"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void editFormIsFilled() throws Exception {
        ArticleForm form = new ArticleForm();
        form.setTitle("Сон");
        when(articleService.toForm(4L)).thenReturn(form);

        mockMvc.perform(get("/admin/articles/4/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article-form"))
                .andExpect(model().attribute("articleForm", form))
                .andExpect(model().attribute("articleId", 4L));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void validArticleIsCreated() throws Exception {
        mockMvc.perform(post("/admin/articles").with(csrf())
                        .param("title", "Сон и мозг")
                        .param("content", "Текст статьи"))
                .andExpect(redirectedUrl("/admin/articles"))
                .andExpect(flash().attributeExists("articleMessage"));

        ArgumentCaptor<ArticleForm> captor = ArgumentCaptor.forClass(ArticleForm.class);
        verify(articleService).create(captor.capture());
        assertEquals("Сон и мозг", captor.getValue().getTitle());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void articleWithoutTitleReturnsForm() throws Exception {
        mockMvc.perform(post("/admin/articles").with(csrf()).param("title", "").param("content", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article-form"))
                .andExpect(model().attributeHasFieldErrors("articleForm", "title", "content"));

        verify(articleService, never()).create(any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void validArticleIsUpdated() throws Exception {
        ArticleForm existing = new ArticleForm();
        when(articleService.toForm(4L)).thenReturn(existing);

        mockMvc.perform(post("/admin/articles/4").with(csrf())
                        .param("title", "Новый заголовок")
                        .param("content", "Текст"))
                .andExpect(redirectedUrl("/admin/articles"));

        verify(articleService).update(eq(4L), any(ArticleForm.class));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void invalidUpdateKeepsArticleId() throws Exception {
        mockMvc.perform(post("/admin/articles/4").with(csrf()).param("title", ""))
                .andExpect(view().name("admin/article-form"))
                .andExpect(model().attribute("articleId", 4L));

        verify(articleService, never()).update(anyLong(), any());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void newArticleFormHasRubrics() throws Exception {
        mockMvc.perform(get("/admin/articles/new"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("rubrics", Article.Rubric.values()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void articleWithRubricIsCreated() throws Exception {
        mockMvc.perform(post("/admin/articles").with(csrf())
                        .param("title", "Сон и мозг")
                        .param("rubric", "SLEEP")
                        .param("content", "Текст статьи"))
                .andExpect(redirectedUrl("/admin/articles"));

        ArgumentCaptor<ArticleForm> captor = ArgumentCaptor.forClass(ArticleForm.class);
        verify(articleService).create(captor.capture());
        assertEquals(Article.Rubric.SLEEP, captor.getValue().getRubric());
    }
}
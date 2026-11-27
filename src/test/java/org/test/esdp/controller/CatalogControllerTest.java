package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.MarkdownService;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = CatalogController.class)
class CatalogControllerTest extends ControllerTestBase {

    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;

    private Course course;
    private CourseText text;
    private CourseStructure structure;
    private CourseTexts texts;

    @BeforeEach
    void setUp() {
        course = Course.builder().title("Нейрофитнес").isPublished(true).build();
        course.setId(5L);
        text = new CourseText("Нейрофитнес", "**Описание**", null, null, null, null, null, null, null, null);
        structure = new CourseStructure(course, List.of());
        texts = new CourseTexts(ContentLanguage.RU, "Нейрофитнес");

        when(courseService.getStructure(5L)).thenReturn(structure);
        when(contentTranslationService.getCourseText(any(), any())).thenReturn(text);
        when(contentTranslationService.getTexts(any(), any())).thenReturn(texts);
        when(markdownService.toHtml("**Описание**")).thenReturn("<p><strong>Описание</strong></p>");
    }

    @Test
    void catalogShowsCourseCards() throws Exception {
        Page<Course> page = new PageImpl<>(List.of(course));
        when(courseService.searchPublished(isNull(), eq(""), eq("order"), any(), eq(2))).thenReturn(page);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of(5L, text));
        when(markdownService.toPlainText("**Описание**")).thenReturn("Описание");

        mockMvc.perform(get("/courses").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("cardTitles", Map.of("5", "Нейрофитнес")))
                .andExpect(model().attribute("cardTexts", Map.of("5", "Описание")));
    }

    @Test
    void catalogSkipsCourseWithoutText() throws Exception {
        Course other = Course.builder().title("Без текста").isPublished(true).build();
        other.setId(6L);
        when(courseService.searchPublished(isNull(), eq(""), eq("order"), any(), eq(0))).thenReturn(new PageImpl<>(List.of(course, other)));
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of(5L, text));
        when(markdownService.toPlainText("**Описание**")).thenReturn("Описание");

        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("cardTitles", Map.of("5", "Нейрофитнес")))
                .andExpect(model().attribute("cardTexts", Map.of("5", "Описание")));
    }

    @Test
    void catalogFiltersByDirection() throws Exception {
        Page<Course> page = new PageImpl<>(List.of(course));
        List<DirectionView> directions = List.of(new DirectionView("recovery", "Восстановление", List.of(course)));
        when(courseService.isDirection("recovery")).thenReturn(true);
        when(courseService.searchPublished(eq("recovery"), eq(""), eq("order"), any(), eq(0))).thenReturn(page);
        when(courseService.getDirections()).thenReturn(directions);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        mockMvc.perform(get("/courses").param("direction", "recovery"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("direction", "recovery"))
                .andExpect(model().attribute("directions", directions));
    }

    @Test
    void catalogIgnoresUnknownDirection() throws Exception {
        Page<Course> page = new PageImpl<>(List.of(course));
        when(courseService.isDirection("space")).thenReturn(false);
        when(courseService.searchPublished(isNull(), eq(""), eq("order"), any(), eq(0))).thenReturn(page);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        mockMvc.perform(get("/courses").param("direction", "space"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attributeDoesNotExist("direction"));
    }

    @Test
    void catalogPassesSearchAndSort() throws Exception {
        Page<Course> page = new PageImpl<>(List.of(course));
        when(courseService.searchPublished(isNull(), eq("сон"), eq("price-desc"), any(), eq(0))).thenReturn(page);
        when(courseService.getCommonAccessDays()).thenReturn(180);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        mockMvc.perform(get("/courses").param("q", "  сон ").param("sort", "price-desc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("query", "сон"))
                .andExpect(model().attribute("sort", "price-desc"))
                .andExpect(model().attribute("accessDays", 180));
    }

    @Test
    void catalogReplacesUnknownSortWithDefault() throws Exception {
        Page<Course> page = new PageImpl<>(List.of());
        when(courseService.searchPublished(isNull(), eq(""), eq("order"), any(), eq(0))).thenReturn(page);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        mockMvc.perform(get("/courses").param("sort", "drop table"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "order"))
                .andExpect(model().attribute("page", page));
    }

    @Test
    void catalogCutsTooLongQuery() throws Exception {
        String longQuery = "а".repeat(150);
        Page<Course> page = new PageImpl<>(List.of());
        when(courseService.searchPublished(isNull(), eq("а".repeat(100)), eq("order"), any(), eq(0))).thenReturn(page);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of());

        mockMvc.perform(get("/courses").param("q", longQuery))
                .andExpect(status().isOk())
                .andExpect(model().attribute("query", "а".repeat(100)));
    }

    @Test
    void guestSeesCourseWithoutAccess() throws Exception {
        mockMvc.perform(get("/courses/5"))
                .andExpect(status().isOk())
                .andExpect(view().name("course"))
                .andExpect(model().attribute("course", course))
                .andExpect(model().attribute("text", text))
                .andExpect(model().attribute("tx", texts))
                .andExpect(model().attribute("structure", structure))
                .andExpect(model().attribute("descriptionHtml", "<p><strong>Описание</strong></p>"))
                .andExpect(model().attribute("hasAccess", false));

        verifyNoInteractions(accessService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithAccessSeesIt() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(accessService.hasAccess(student, 5L)).thenReturn(true);

        mockMvc.perform(get("/courses/5"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("hasAccess", true));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithoutAccessSeesBuyButton() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(accessService.hasAccess(student, 5L)).thenReturn(false);

        mockMvc.perform(get("/courses/5"))
                .andExpect(model().attribute("hasAccess", false));
    }

    @Test
    void unpublishedCourseGets404() throws Exception {
        course.setIsPublished(false);

        mockMvc.perform(get("/courses/5"))
                .andExpect(status().isNotFound());
    }
}

package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.dto.CourseText;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.model.Course;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.SitePageService;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = HomeController.class)
class HomeControllerTest extends ControllerTestBase {

    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;
    @MockitoBean
    private MarkdownService markdownService;
    @MockitoBean
    private SitePageService sitePageService;

    @Test
    void homeShowsPublishedCoursesWithTranslatedCards() throws Exception {
        Course first = Course.builder().title("Нейрофитнес").build();
        first.setId(1L);
        Course second = Course.builder().title("Без перевода").build();
        second.setId(2L);
        List<Course> courses = List.of(first, second);
        CourseText text = new CourseText("Neurofitness", "**Описание**", null, null, null, null, null, null, null, null);

        List<DirectionView> directions = List.of(new DirectionView("recovery", "Восстановление", courses));
        when(courseService.findPublishedCourses()).thenReturn(courses);
        when(courseService.getDirections()).thenReturn(directions);
        when(contentTranslationService.getCourseTexts(any(), any())).thenReturn(Map.of(1L, text));
        when(markdownService.toPlainText("**Описание**")).thenReturn("Описание");

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("courses", courses))
                .andExpect(model().attribute("corporateCourses", courses))
                .andExpect(model().attribute("directions", directions))
                .andExpect(model().attribute("cardTitles", Map.of("1", "Neurofitness")))
                .andExpect(model().attribute("cardTexts", Map.of("1", "Описание")))
                .andExpect(model().attributeExists("corporateRequestForm"));
    }

    @Test
    void homeKeepsCorporateFormAfterError() throws Exception {
        CorporateRequestForm form = new CorporateRequestForm();
        form.setCompanyName("ОсОО Тест");
        when(courseService.findPublishedCourses()).thenReturn(List.of());

        mockMvc.perform(get("/").flashAttr("corporateRequestForm", form))
                .andExpect(status().isOk())
                .andExpect(model().attribute("corporateRequestForm", form));
    }
}

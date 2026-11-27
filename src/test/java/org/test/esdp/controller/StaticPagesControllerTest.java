package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.Course;
import org.test.esdp.service.CourseService;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {AboutController.class, LegalController.class})
class StaticPagesControllerTest extends ControllerTestBase {

    @MockitoBean
    private CourseService courseService;

    @ParameterizedTest
    @CsvSource({
            "/about, about",
            "/expert, expert",
            "/corporate, corporate",
            "/legal/offer, legal/offer",
            "/legal/privacy, legal/privacy",
            "/legal/personal-data, legal/personal-data"
    })
    void guestOpensPublicPage(String url, String template) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(view().name(template))
                .andExpect(model().attribute("currentPath", url));
    }

    @Test
    void corporatePageHasCoursesAndEmptyForm() throws Exception {
        List<Course> courses = List.of(mock(Course.class));
        when(courseService.findPublishedCourses()).thenReturn(courses);

        mockMvc.perform(get("/corporate"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("corporateCourses", courses))
                .andExpect(model().attributeExists("corporateRequestForm"));
    }
}

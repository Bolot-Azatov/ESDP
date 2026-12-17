package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import jakarta.servlet.http.Cookie;
import org.test.esdp.dto.SitePageView;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Course;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.SitePageService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = {AboutController.class, LegalController.class})
class StaticPagesControllerTest extends ControllerTestBase {

    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private SitePageService sitePageService;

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

    @Test
    void expertPageShowsDiplomaAndCertificate() throws Exception {
        mockMvc.perform(get("/expert"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/expert/diploma-health-coach.jpg")))
                .andExpect(content().string(containsString("/images/expert/certificate-preventive-nutritionist.jpg")));
    }

    @Test
    void legalPageIsLoadedBySlug() throws Exception {
        SitePageView page = new SitePageView("Публичная оферта", "<p>Текст</p>");
        when(sitePageService.getPage("legal-offer", ContentLanguage.RU)).thenReturn(page);

        mockMvc.perform(get("/legal/offer"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page));
    }

    @Test
    void pageIsLoadedInChosenLanguage() throws Exception {
        SitePageView page = new SitePageView("About the school", "<p>Text</p>");
        when(sitePageService.getPage("about", ContentLanguage.EN)).thenReturn(page);

        mockMvc.perform(get("/about").cookie(new Cookie("brain_ecology_lang", "en")))
                .andExpect(status().isOk())
                .andExpect(model().attribute("page", page));
    }
}

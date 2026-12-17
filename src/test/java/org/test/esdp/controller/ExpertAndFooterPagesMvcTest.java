package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.service.SitePageService;
import org.test.esdp.service.UserService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AboutController.class)
@Import(SecurityConfig.class)
class ExpertAndFooterPagesMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private SitePageService sitePageService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private PracticeService practiceService;
    @MockitoBean
    private CuratorDashboardService curatorDashboardService;
    @MockitoBean
    private ContentTranslationService contentTranslationService;
    @MockitoBean
    private RateLimitService rateLimitService;
    @MockitoBean
    private CaptchaService captchaService;

    @Test
    void expertPageShowsDiplomaAndCertificate() throws Exception {
        mockMvc.perform(get("/expert"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/expert/diploma-health-coach.jpg")))
                .andExpect(content().string(containsString("/images/expert/certificate-preventive-nutritionist.jpg")));
    }

    @Test
    void footerShowsSellerRequisitesWithoutPhonePlaceholder() throws Exception {
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("10106197610044")))
                .andExpect(content().string(containsString("mailto:brainecology.kg@gmail.com")))
                .andExpect(content().string(not(containsString("tel:["))));
    }

    @Test
    void aboutPageShowsMethodologyModelAndLearningTools() throws Exception {
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/images/about/brain-ecology-model.webp")))
                .andExpect(content().string(containsString("Brain Profile")))
                .andExpect(content().string(not(containsString("about.values"))));
    }
}

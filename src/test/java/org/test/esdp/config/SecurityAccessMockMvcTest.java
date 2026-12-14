package org.test.esdp.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.Filter;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SecurityAccessMockMvcTest.TestEndpoints.class)
@Import({
        SecurityConfig.class,
        SecurityAccessMockMvcTest.TestEndpoints.class
})
class SecurityAccessMockMvcTest {

    private static final String SAVED_REQUEST = "SPRING_SECURITY_SAVED_REQUEST";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    @MockitoBean
    PracticeService practiceService;
    @MockitoBean
    CuratorDashboardService curatorDashboardService;

    @MockitoBean
    UserRepository userRepository;

    @MockitoBean
    private RateLimitService rateLimitService;
    @MockitoBean
    private CaptchaService captchaService;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @Test
    void loginRateLimitFilterRunsBeforeCloudflareCaptchaFilter() {
        List<Filter> filters = springSecurityFilterChain.getFilters("/login");
        int limit = -1;
        int captcha = -1;
        for (int i = 0; i < filters.size(); i++) {
            if (filters.get(i) instanceof LoginRateLimitFilter) limit = i;
            if (filters.get(i) instanceof CaptchaLoginFilter) captcha = i;
        }
        org.junit.jupiter.api.Assertions.assertTrue(limit >= 0 && captcha > limit);
    }

    @Test
    void guestIsRedirectedFromProtectedPages() throws Exception {
        for (String path : new String[]{
                "/cabinet", "/cabinet/courses", "/learn/1/lessons/1",
                "/admin", "/admin/stats", "/curator", "/curator/students"
        }) {
            mockMvc.perform(get(path))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void guestIsReturnedToProtectedPageAfterLogin() throws Exception {
        mockMvc.perform(get("/cabinet/courses"))
                .andExpect(redirectedUrl("/login"))
                .andExpect(request().sessionAttribute(SAVED_REQUEST, notNullValue()));
    }

    @Test
    void unknownPageIsNotRememberedForRedirectAfterLogin() throws Exception {
        mockMvc.perform(get("/no-such-page"))
                .andExpect(status().isNotFound())
                .andExpect(request().sessionAttributeDoesNotExist(SAVED_REQUEST));
    }

    @Test
    void pagesSendReferrerPolicyAndSameOriginFrameOptions() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));
    }

    @Test
    void publicPagesAreAccessibleWithoutLogin() throws Exception {
        for (String path : new String[]{"/", "/courses", "/blog"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk());
        }
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotAccessAdminOrCuratorPages() throws Exception {
        for (String path : new String[]{
                "/admin", "/admin/stats", "/curator", "/curator/students"
        }) {
            mockMvc.perform(get(path))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(get("/cabinet"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/learn/1/lessons/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CURATOR")
    void curatorCanAccessCuratorButNotAdmin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/stats"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/curator"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/curator/students"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAccessAdminAndCuratorPages() throws Exception {
        for (String path : new String[]{
                "/admin", "/admin/stats", "/curator", "/curator/students"
        }) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk());
        }
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void postWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/cabinet/test-action"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void postWithCsrfIsAllowed() throws Exception {
        mockMvc.perform(post("/cabinet/test-action").with(csrf()))
                .andExpect(status().isOk());
    }

    @RestController
    public static class TestEndpoints {

        @GetMapping({
                "/", "/courses", "/blog",
                "/cabinet", "/cabinet/courses", "/learn/1/lessons/1",
                "/admin", "/admin/stats", "/curator", "/curator/students"
        })
        public String getPage() {
            return "ok";
        }

        @PostMapping(value = "/cabinet/test-action", produces = MediaType.TEXT_PLAIN_VALUE)
        public String update() {
            return "ok";
        }
    }
}

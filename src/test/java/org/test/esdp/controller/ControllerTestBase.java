package org.test.esdp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

@Import({SecurityConfig.class, ControllerTestBase.NoTemplateConfig.class})
abstract class ControllerTestBase {

    static final String STUDENT = "student@test.local";
    static final String ADMIN = "admin@test.local";
    static final String CURATOR = "curator@test.local";

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected UserService userService;
    @MockitoBean
    protected UserRepository userRepository;
    @MockitoBean
    protected PracticeService practiceService;
    @MockitoBean
    protected CuratorDashboardService curatorDashboardService;
    @MockitoBean
    protected RateLimitService rateLimitService;
    @MockitoBean
    protected CaptchaService captchaService;

    protected User user(Long id, String email) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setFirstName("Айбек");
        user.setLastName("Осмонов");
        user.setIsEmailVerified(true);
        return user;
    }

    @TestConfiguration
    static class NoTemplateConfig {

        @Bean
        InternalResourceViewResolver noTemplateViewResolver() {
            InternalResourceViewResolver resolver = new InternalResourceViewResolver("/templates/", ".ftlh");
            resolver.setOrder(Ordered.HIGHEST_PRECEDENCE);
            return resolver;
        }
    }
}

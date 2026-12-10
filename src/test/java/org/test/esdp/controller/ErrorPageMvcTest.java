package org.test.esdp.controller;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.autoconfigure.error.DefaultErrorViewResolver;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.service.UserService;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * SCRUM-612: вошедший пользователь при падении шаблона видит оформленную страницу error/500,
 * а не голую страницу Tomcat с ошибкой «Cannot expose request attribute».
 */
@WebMvcTest(controllers = ErrorPageMvcTest.BrokenPageController.class)
@Import({SecurityConfig.class, ErrorPageMvcTest.BrokenPageController.class, ErrorPageMvcTest.ErrorViewConfig.class})
@WithMockUser(username = ErrorPageMvcTest.STUDENT, roles = "STUDENT")
class ErrorPageMvcTest {

    static final String STUDENT = "student@test.local";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private PracticeService practiceService;
    @MockitoBean
    private CuratorDashboardService curatorDashboardService;
    @MockitoBean
    private RateLimitService rateLimitService;
    @MockitoBean
    private CaptchaService captchaService;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(7L);
        user.setEmail(STUDENT);
        user.setFirstName("Айбек");
        user.setLastName("Осмонов");
        user.setRole(User.Role.STUDENT);
        user.setIsEmailVerified(true);
        when(userService.getByEmail(STUDENT)).thenReturn(user);
    }

    @Test
    void brokenTemplateShowsDesignedErrorPageToLoggedInUser() throws Exception {
        AtomicReference<MockHttpServletRequest> failed = new AtomicReference<>();

        assertThrows(ServletException.class, () -> mockMvc.perform(get("/test/broken-page")
                .accept(MediaType.TEXT_HTML)
                .with(request -> {
                    failed.set(request);
                    return request;
                })));

        // Модель упавшей страницы не осталась в атрибутах запроса — именно она ломала /error
        assertNull(failed.get().getAttribute("currentUser"));
        assertNull(failed.get().getAttribute("org.springframework.validation.BindingResult.currentUser"));
        assertNull(failed.get().getAttribute("springMacroRequestContext"));

        // Как Tomcat: тот же запрос со всеми его атрибутами уходит на /error
        mockMvc.perform(get("/error")
                        .accept(MediaType.TEXT_HTML)
                        .with(request -> {
                            MockHttpServletRequest source = failed.get();
                            for (String name : Collections.list(source.getAttributeNames())) {
                                request.setAttribute(name, source.getAttribute(name));
                            }
                            request.setDispatcherType(DispatcherType.ERROR);
                            request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 500);
                            request.setAttribute(RequestDispatcher.ERROR_REQUEST_URI, "/test/broken-page");
                            return request;
                        }))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(content().string(containsString("class=\"error-page\"")))
                // шапка для вошедшего пользователя: есть выход, нет кнопки «Войти»
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(not(containsString("href=\"/login\""))));
    }

    @Test
    void valueInRequestAndModelDoesNotBreakPage() throws Exception {
        // Так работают страницы лимита попыток: фильтр кладёт rateLimitMinutes в запрос, контроллер — в модель
        mockMvc.perform(get("/test/request-and-model").requestAttr("rateLimitMinutes", 7))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<p>7</p>")));
    }

    // В срезе @WebMvcTest нет DefaultErrorViewResolver, который в приложении находит templates/error/500.ftlh
    @TestConfiguration
    static class ErrorViewConfig {

        @Bean
        DefaultErrorViewResolver errorViewResolver(ApplicationContext context) {
            return new DefaultErrorViewResolver(context, new WebProperties.Resources());
        }
    }

    @Controller
    static class BrokenPageController {

        @GetMapping("/test/broken-page")
        String brokenPage() {
            return "test/broken-page";
        }

        @GetMapping("/test/request-and-model")
        String requestAndModel(HttpServletRequest request, Model model) {
            model.addAttribute("rateLimitMinutes", request.getAttribute("rateLimitMinutes"));
            return "test/request-and-model";
        }
    }
}

package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.EmailVerificationService;
import org.test.esdp.service.PasswordResetService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "student@test.local")
class VerifyEmailPageMvcTest {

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
    private EmailVerificationService emailVerificationService;
    @MockitoBean
    private PasswordResetService passwordResetService;

    @Test
    void waitBeforeResendIsShownInMinutesAndSeconds() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        user.setFirstName("Тест");
        user.setRole(User.Role.STUDENT);
        user.setIsEmailVerified(false);
        when(userService.getByEmail("student@test.local")).thenReturn(user);

        mockMvc.perform(get("/verify-email").flashAttr("resendSecondsLeft", 125L))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("через 2:05.")))
                .andExpect(content().string(containsString("data-seconds-left=\"125\"")))
                .andExpect(content().string(not(containsString("{0}"))));
    }
}

package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.mock.web.MockHttpSession;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.dto.ResetPasswordForm;
import org.test.esdp.exception.EmailAlreadyExistsException;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.ResendTooSoonException;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.model.User;
import org.test.esdp.service.EmailVerificationService;
import org.test.esdp.service.PasswordResetService;
import org.test.esdp.service.RateLimitService;

import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = AuthController.class)
class AuthControllerTest extends ControllerTestBase {

    @MockitoBean
    private EmailVerificationService emailVerificationService;
    @MockitoBean
    private PasswordResetService passwordResetService;

    private MockHttpServletRequestBuilder registerRequest(String password, String confirm) {
        return post("/register").with(csrf())
                .param("name", "Айбек")
                .param("lastName", "Осмонов")
                .param("email", "new@test.local")
                .param("password", password)
                .param("confirmPassword", confirm)
                .param("agreement", "true");
    }

    @Test
    void guestSeesRegisterForm() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registerForm"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void loggedInUserIsSentToCabinetFromRegister() throws Exception {
        when(userService.getByEmail(STUDENT)).thenReturn(user(1L, STUDENT));

        mockMvc.perform(get("/register"))
                .andExpect(redirectedUrl("/cabinet"));
        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(redirectedUrl("/cabinet"));

        verify(userService, never()).register(any());
    }

    @Test
    void validRegistrationRedirectsToLogin() throws Exception {
        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(userService).register(any(RegisterForm.class));
    }

    @Test
    void invalidRegistrationReturnsForm() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("name", "")
                        .param("email", "not-an-email")
                        .param("password", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "name", "email", "password", "agreement"));

        verify(userService, never()).register(any());
    }

    @Test
    void takenEmailIsShownOnForm() throws Exception {
        doThrow(new EmailAlreadyExistsException("exists")).when(userService).register(any());

        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrorCode("registerForm", "email", "auth.register.email.exists"));
    }

    @Test
    void differentPasswordsAreShownOnForm() throws Exception {
        doThrow(new PasswordMismatchException("mismatch")).when(userService).register(any());

        mockMvc.perform(registerRequest("secret123", "other1234"))
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrorCode("registerForm", "confirmPassword", "auth.password.mismatch"));
    }

    @Test
    void wrongPhoneReturnsFormWithError() throws Exception {
        mockMvc.perform(registerRequest("secret123", "secret123").param("phone", "call me"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "phone"));

        verify(userService, never()).register(any());
    }

    @Test
    void phoneIsPassedToService() throws Exception {
        mockMvc.perform(registerRequest("secret123", "secret123").param("phone", "+996 (555) 12-34-56"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        ArgumentCaptor<RegisterForm> captor = ArgumentCaptor.forClass(RegisterForm.class);
        verify(userService).register(captor.capture());
        assertEquals("+996 (555) 12-34-56", captor.getValue().getPhone());
    }

    @Test
    void registerWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/register").param("email", "new@test.local"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginPageShowsMessages() throws Exception {
        mockMvc.perform(get("/login").param("error", "").param("registered", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attribute("error", true))
                .andExpect(model().attribute("registered", true))
                .andExpect(model().attribute("reset", false));
    }

    @Test
    void failedLoginRetainsEmailOnlyForOneRedirect() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/login").session(session).with(csrf())
                        .param("email", STUDENT)
                        .param("password", "incorrect-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        assertEquals(STUDENT, session.getAttribute("lastFailedLoginEmail"));

        mockMvc.perform(get("/login").session(session).param("error", ""))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loginEmail", STUDENT));

        assertNull(session.getAttribute("lastFailedLoginEmail"));
    }

    @Test
    void loginFailureDoesNotSaveNonEmailInput() throws Exception {
        MockHttpSession session = new MockHttpSession();
        mockMvc.perform(post("/login").session(session).with(csrf())
                        .param("email", "password typed in email field")
                        .param("password", "some-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));

        assertNull(session.getAttribute("lastFailedLoginEmail"));
    }

    @Test
    void loginPageConsumesStaleEmailWithoutShowingItAfterNormalVisit() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("lastFailedLoginEmail", STUDENT);

        mockMvc.perform(get("/login").session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("loginEmail", ""));

        assertNull(session.getAttribute("lastFailedLoginEmail"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void loggedInUserIsSentToCabinetFromLogin() throws Exception {
        when(userService.getByEmail(STUDENT)).thenReturn(user(1L, STUDENT));

        mockMvc.perform(get("/login"))
                .andExpect(redirectedUrl("/cabinet"));
    }

    @Test
    @WithMockUser(username = "gone@test.local")
    void deletedUserIsTreatedAsGuest() throws Exception {
        when(userService.getByEmail("gone@test.local")).thenThrow(new UsernameNotFoundException("gone"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void forgotPasswordPageOpens() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("forgot-password"));
    }

    @Test
    void forgotPasswordWithoutEmailShowsError() throws Exception {
        mockMvc.perform(post("/forgot-password").with(csrf()).param("email", " "))
                .andExpect(view().name("forgot-password"))
                .andExpect(model().attribute("emailError", true));

        verifyNoInteractions(passwordResetService);
    }

    @Test
    void forgotPasswordSendsLetter() throws Exception {
        mockMvc.perform(post("/forgot-password").with(csrf()).param("email", STUDENT))
                .andExpect(status().isOk())
                .andExpect(view().name("forgot-password-sent"));

        verify(passwordResetService).requestResetWithCaptcha(eq(STUDENT), eq("127.0.0.1"), any(BooleanSupplier.class));
    }

    @Test
    void forgotPasswordPassesClientIpToService() throws Exception {
        mockMvc.perform(post("/forgot-password").with(csrf())
                        .with(request -> {
                            request.setRemoteAddr("203.0.113.9");
                            return request;
                        })
                        .param("email", STUDENT))
                .andExpect(status().isOk())
                .andExpect(view().name("forgot-password-sent"));

        verify(passwordResetService).requestResetWithCaptcha(eq(STUDENT), eq("203.0.113.9"), any(BooleanSupplier.class));
    }

    @Test
    void forgotPasswordRateLimitReturns429WithRetryAfter() throws Exception {
        when(passwordResetService.requestResetWithCaptcha(eq(STUDENT), eq("203.0.113.9"), any(BooleanSupplier.class)))
                .thenThrow(new RateLimitExceededException(121));

        mockMvc.perform(post("/forgot-password").with(csrf())
                        .with(request -> {
                            request.setRemoteAddr("203.0.113.9");
                            return request;
                        })
                        .param("email", STUDENT))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "121"))
                .andExpect(view().name("forgot-password"))
                .andExpect(model().attribute("rateLimitMinutes", 3L))
                .andExpect(model().attribute("email", STUDENT));
    }

    @Test
    void resetPageWithoutTokenIsInvalid() throws Exception {
        mockMvc.perform(get("/reset-password"))
                .andExpect(view().name("reset-password-invalid"));
    }

    @Test
    void resetPageWithExpiredTokenIsInvalid() throws Exception {
        when(passwordResetService.isValid("old")).thenReturn(false);

        mockMvc.perform(get("/reset-password").param("token", "old"))
                .andExpect(view().name("reset-password-invalid"));
    }

    @Test
    void resetPageWithValidTokenShowsForm() throws Exception {
        when(passwordResetService.isValid("abc")).thenReturn(true);

        ResetPasswordForm form = (ResetPasswordForm) mockMvc.perform(get("/reset-password").param("token", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("reset-password"))
                .andReturn().getModelAndView().getModel().get("resetPasswordForm");

        assertEquals("abc", form.getToken());
    }

    @Test
    void newPasswordIsSaved() throws Exception {
        when(passwordResetService.isValid("abc")).thenReturn(true);

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "newpass123")
                        .param("confirmPassword", "newpass123"))
                .andExpect(redirectedUrl("/login?reset"));

        verify(passwordResetService).resetPassword("abc", "newpass123");
    }

    @Test
    void resetWithInvalidTokenIsRejected() throws Exception {
        when(passwordResetService.isValid("bad")).thenReturn(false);

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "bad")
                        .param("password", "newpass123")
                        .param("confirmPassword", "newpass123"))
                .andExpect(view().name("reset-password-invalid"));

        verify(passwordResetService, never()).resetPassword(anyString(), anyString());
    }

    @Test
    void resetWithShortPasswordReturnsForm() throws Exception {
        when(passwordResetService.isValid("abc")).thenReturn(true);

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "123")
                        .param("confirmPassword", "123"))
                .andExpect(view().name("reset-password"))
                .andExpect(model().attributeHasFieldErrors("resetPasswordForm", "password"));
    }

    @Test
    void resetWithDifferentPasswordsReturnsForm() throws Exception {
        when(passwordResetService.isValid("abc")).thenReturn(true);

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "newpass123")
                        .param("confirmPassword", "other1234"))
                .andExpect(view().name("reset-password"))
                .andExpect(model().attributeHasFieldErrorCode("resetPasswordForm", "confirmPassword", "auth.password.mismatch"));

        verify(passwordResetService, never()).resetPassword(anyString(), anyString());
    }

    @Test
    void resetWithUsedTokenShowsInvalidPage() throws Exception {
        when(passwordResetService.isValid("abc")).thenReturn(true);
        doThrow(new InvalidTokenException("used")).when(passwordResetService).resetPassword("abc", "newpass123");

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "newpass123")
                        .param("confirmPassword", "newpass123"))
                .andExpect(view().name("reset-password-invalid"));
    }

    @Test
    void verifyWithValidTokenConfirmsEmail() throws Exception {
        when(emailVerificationService.verifyToken("abc")).thenReturn(true);

        mockMvc.perform(get("/verify").param("token", "abc"))
                .andExpect(view().name("verify-result"))
                .andExpect(model().attribute("verified", true))
                .andExpect(model().attribute("alreadyVerified", false));
    }

    @Test
    void verifyTwiceSaysAlreadyVerified() throws Exception {
        when(emailVerificationService.verifyToken("abc")).thenReturn(false);

        mockMvc.perform(get("/verify").param("token", "abc"))
                .andExpect(model().attribute("verified", true))
                .andExpect(model().attribute("alreadyVerified", true));
    }

    @Test
    void verifyWithBadTokenFails() throws Exception {
        when(emailVerificationService.verifyToken("bad")).thenThrow(new InvalidTokenException("bad"));

        mockMvc.perform(get("/verify").param("token", "bad"))
                .andExpect(model().attribute("verified", false));
    }

    @Test
    void verifyWithoutTokenFails() throws Exception {
        mockMvc.perform(get("/verify"))
                .andExpect(model().attribute("verified", false));

        verifyNoInteractions(emailVerificationService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void unverifiedUserSeesVerifyNotice() throws Exception {
        User student = user(1L, STUDENT);
        student.setIsEmailVerified(false);
        when(userService.getByEmail(STUDENT)).thenReturn(student);

        mockMvc.perform(get("/verify-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("verify-email"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void verifiedUserIsSentToCabinet() throws Exception {
        when(userService.getByEmail(STUDENT)).thenReturn(user(1L, STUDENT));

        mockMvc.perform(get("/verify-email"))
                .andExpect(redirectedUrl("/cabinet"));
    }

    @Test
    @WithMockUser(username = "gone@test.local")
    void verifyNoticeWithoutUserGoesToLogin() throws Exception {
        when(userService.getByEmail("gone@test.local")).thenThrow(new UsernameNotFoundException("gone"));

        mockMvc.perform(get("/verify-email"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void resendSendsNewLetter() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(emailVerificationService.resend(student)).thenReturn(true);

        mockMvc.perform(post("/verify/resend").with(csrf()))
                .andExpect(redirectedUrl("/verify-email"))
                .andExpect(flash().attribute("verificationSent", true));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void resendFailureIsShown() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(emailVerificationService.resend(student)).thenReturn(false);

        mockMvc.perform(post("/verify/resend").with(csrf()))
                .andExpect(flash().attribute("verificationFailed", true));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void resendTooSoonShowsSecondsLeft() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(emailVerificationService.resend(student)).thenThrow(new ResendTooSoonException(42));

        mockMvc.perform(post("/verify/resend").with(csrf()))
                .andExpect(flash().attribute("resendSecondsLeft", 42L));
    }

    @Test
    void guestCannotResend() throws Exception {
        mockMvc.perform(post("/verify/resend").with(csrf()))
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(emailVerificationService);
    }

    @Test
    void registerSpamReturns429() throws Exception {
        doThrow(new RateLimitExceededException(600)).when(rateLimitService).acquireAll(any(RateLimitService.Rule[].class));

        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "600"))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("rateLimitMinutes", 10L));

        verify(userService, never()).register(any());
    }

    @Test
    void resetPasswordSpamReturns429() throws Exception {
        doThrow(new RateLimitExceededException(60)).when(rateLimitService).acquireAll(any(RateLimitService.Rule[].class));

        mockMvc.perform(post("/reset-password").with(csrf())
                        .param("token", "abc")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isTooManyRequests())
                .andExpect(view().name("reset-password"));

        verify(passwordResetService, never()).resetPassword(anyString(), anyString());
    }

    @Test
    void registrationRateLimitRejectsBeforeCaptcha() throws Exception {
        doThrow(new RateLimitExceededException(67))
                .when(rateLimitService).acquireAll(any(RateLimitService.Rule[].class));

        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "67"));

        verify(captchaService, never()).rejects(any());
        verify(userService, never()).register(any());
    }

    @Test
    void registerWithoutCaptchaIsRejected() throws Exception {
        when(captchaService.rejects(any())).thenReturn(true);

        mockMvc.perform(registerRequest("secret123", "secret123"))
                .andExpect(view().name("register"))
                .andExpect(model().attribute("captchaError", true));

        verify(userService, never()).register(any());
    }

    @Test
    void forgotPasswordWithoutCaptchaIsRejected() throws Exception {
        when(captchaService.rejects(any())).thenReturn(true);

        when(passwordResetService.requestResetWithCaptcha(eq(STUDENT), anyString(), any(BooleanSupplier.class)))
                .thenAnswer(call -> call.<BooleanSupplier>getArgument(2).getAsBoolean());

        mockMvc.perform(post("/forgot-password").with(csrf()).param("email", STUDENT))
                .andExpect(view().name("forgot-password"))
                .andExpect(model().attribute("captchaError", true));

        verify(passwordResetService).requestResetWithCaptcha(eq(STUDENT), anyString(), any(BooleanSupplier.class));
    }

    @Test
    void loginWithoutCaptchaGoesBackToLoginPage() throws Exception {
        when(captchaService.rejects(any())).thenReturn(true);

        mockMvc.perform(post("/login").with(csrf()).param("email", STUDENT).param("password", "secret123"))
                .andExpect(redirectedUrl("/login?captcha"));
    }

    @Test
    void loginPageShowsCaptchaError() throws Exception {
        mockMvc.perform(get("/login").param("captcha", ""))
                .andExpect(model().attribute("captchaError", true));
    }
}

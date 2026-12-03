package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.ChangePasswordForm;
import org.test.esdp.dto.ProfileForm;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.WrongPasswordException;
import org.test.esdp.model.User;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.UserSessionService;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = ProfileController.class)
class ProfileControllerTest extends ControllerTestBase {

    @MockitoBean
    private UserSessionService userSessionService;
    @MockitoBean
    private TelegramBotService telegramBotService;

    private User student;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        student.setPhone("+996 555 123 456");
        when(userService.getByEmail(STUDENT)).thenReturn(student);
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void profileFormIsFilledWithUserData() throws Exception {
        ProfileForm form = (ProfileForm) mockMvc.perform(get("/cabinet/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/profile"))
                .andExpect(model().attribute("profileUser", student))
                .andExpect(model().attributeExists("changePasswordForm"))
                .andExpect(model().attribute("telegramEnabled", false))
                .andReturn().getModelAndView().getModel().get("profileForm");

        assertEquals("Айбек", form.getName());
        assertEquals("Осмонов", form.getLastName());
        assertEquals("+996 555 123 456", form.getPhone());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void validProfileIsSaved() throws Exception {
        mockMvc.perform(post("/cabinet/profile").with(csrf())
                        .param("name", "Азамат")
                        .param("lastName", "Беков")
                        .param("phone", "+996 700 000 000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/profile"))
                .andExpect(flash().attribute("profileSaved", true));

        ArgumentCaptor<ProfileForm> captor = ArgumentCaptor.forClass(ProfileForm.class);
        verify(userService).updateProfile(eq(STUDENT), captor.capture());
        assertEquals("Азамат", captor.getValue().getName());
        assertEquals("Беков", captor.getValue().getLastName());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void invalidProfileReturnsFormWithErrors() throws Exception {
        mockMvc.perform(post("/cabinet/profile").with(csrf())
                        .param("name", "")
                        .param("lastName", "Беков")
                        .param("phone", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/profile"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "name", "phone"))
                .andExpect(model().attribute("profileUser", student));

        verify(userService, never()).updateProfile(anyString(), any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void profileWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/cabinet/profile").param("name", "Азамат").param("lastName", "Беков"))
                .andExpect(status().isForbidden());

        verify(userService, never()).updateProfile(anyString(), any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void passwordIsChangedAndOtherSessionsAreExpired() throws Exception {
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(post("/cabinet/profile/password").with(csrf())
                        .session(session)
                        .param("oldPassword", "old12345")
                        .param("newPassword", "new12345")
                        .param("confirmPassword", "new12345"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/profile"))
                .andExpect(flash().attribute("passwordChanged", true));

        verify(userService).changePassword(eq(STUDENT), any(ChangePasswordForm.class));
        verify(userSessionService).expireOtherSessions(student, session.getId());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void shortNewPasswordIsRejected() throws Exception {
        mockMvc.perform(post("/cabinet/profile/password").with(csrf())
                        .param("oldPassword", "old12345")
                        .param("newPassword", "123")
                        .param("confirmPassword", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/profile"))
                .andExpect(model().attributeHasFieldErrors("changePasswordForm", "newPassword"))
                .andExpect(model().attributeExists("profileForm"));

        verify(userService, never()).changePassword(anyString(), any());
        verifyNoInteractions(userSessionService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void wrongOldPasswordIsShownOnForm() throws Exception {
        doThrow(new WrongPasswordException()).when(userService).changePassword(anyString(), any());

        mockMvc.perform(post("/cabinet/profile/password").with(csrf())
                        .param("oldPassword", "wrong123")
                        .param("newPassword", "new12345")
                        .param("confirmPassword", "new12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/profile"))
                .andExpect(model().attributeHasFieldErrorCode("changePasswordForm", "oldPassword", "password.wrong"));

        verifyNoInteractions(userSessionService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void differentPasswordsAreShownOnForm() throws Exception {
        doThrow(new PasswordMismatchException("mismatch")).when(userService).changePassword(anyString(), any());

        mockMvc.perform(post("/cabinet/profile/password").with(csrf())
                        .param("oldPassword", "old12345")
                        .param("newPassword", "new12345")
                        .param("confirmPassword", "other123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("changePasswordForm", "confirmPassword", "password.mismatch"));

        verifyNoInteractions(userSessionService);
    }
}
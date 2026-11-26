package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.service.SupportService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(CabinetMessageController.class)
class CabinetMessageControllerTest extends ControllerTestBase {

    @MockitoBean
    private SupportService supportService;

    private User student;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
    }

    @Test
    void guestRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/messages"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void guestOnUnknownPageGetsNotFound() throws Exception {
        mockMvc.perform(get("/cabinet/no-such-page"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void messagesPageShowsThreads() throws Exception {
        SupportThread thread = new SupportThread();
        when(supportService.getStudentThreads(student, 0, 20)).thenReturn(new PageImpl<>(List.of(thread)));

        mockMvc.perform(get("/cabinet/messages"))
                .andExpect(status().isOk())
                .andExpect(view().name("messages"))
                .andExpect(model().attribute("threads", List.of(thread)))
                .andExpect(model().attributeExists("page"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void threadPageShowsThread() throws Exception {
        SupportThread thread = new SupportThread();
        when(supportService.getForUser(10L, student)).thenReturn(thread);

        mockMvc.perform(get("/cabinet/messages/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("message-thread"))
                .andExpect(model().attribute("thread", thread))
                .andExpect(model().attribute("me", student));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void unknownThreadGives404() throws Exception {
        when(supportService.getForUser(99L, student)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/cabinet/messages/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void foreignThreadGives403() throws Exception {
        when(supportService.getForUser(11L, student)).thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        mockMvc.perform(get("/cabinet/messages/11"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void replyToThread_redirectsToThread() throws Exception {
        mockMvc.perform(post("/cabinet/messages/10")
                        .param("text", "Мой ответ куратору")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/messages/10"))
                .andExpect(flash().attributeCount(0));

        verify(supportService).reply(eq(10L), eq(student), eq("Мой ответ куратору"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void replyToClosedThreadShowsError() throws Exception {
        doThrow(new IllegalArgumentException("Вопрос закрыт, писать в него нельзя"))
                .when(supportService).reply(10L, student, "Ещё вопрос");

        mockMvc.perform(post("/cabinet/messages/10").param("text", "Ещё вопрос").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/messages/10"))
                .andExpect(flash().attribute("replyError", "Вопрос закрыт, писать в него нельзя"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void replyToForeignThreadGives403() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN)).when(supportService).reply(11L, student, "Ответ");

        mockMvc.perform(post("/cabinet/messages/11").param("text", "Ответ").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void replyWithoutCsrfGets403() throws Exception {
        mockMvc.perform(post("/cabinet/messages/10").param("text", "Ответ"))
                .andExpect(status().isForbidden());

        verify(supportService, never()).reply(any(), any(), any());
    }
}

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

@WebMvcTest(CuratorQuestionController.class)
class CuratorQuestionControllerTest extends ControllerTestBase {

    @MockitoBean
    private SupportService supportService;

    private User curator;

    @BeforeEach
    void setUp() {
        curator = user(2L, CURATOR);
        when(userService.getByEmail(CURATOR)).thenReturn(curator);
    }

    @Test
    void guestRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/curator/questions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/curator/questions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void questionsPageShowsThreads() throws Exception {
        SupportThread thread = new SupportThread();
        when(supportService.getCuratorThreads(curator, null, 1, 20)).thenReturn(new PageImpl<>(List.of(thread)));

        mockMvc.perform(get("/curator/questions").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/questions"))
                .andExpect(model().attribute("threads", List.of(thread)))
                .andExpect(model().attribute("tab", "all"))
                .andExpect(model().attributeExists("page"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void waitingTabShowsOnlyWaitingQuestions() throws Exception {
        SupportThread thread = new SupportThread();
        when(supportService.getCuratorThreads(curator, SupportThread.ThreadStatus.WAITING_CURATOR, 0, 20))
                .thenReturn(new PageImpl<>(List.of(thread)));

        mockMvc.perform(get("/curator/questions").param("status", "waiting"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("threads", List.of(thread)))
                .andExpect(model().attribute("tab", "waiting"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void closedTabShowsClosedQuestions() throws Exception {
        when(supportService.getCuratorThreads(curator, SupportThread.ThreadStatus.CLOSED, 0, 20))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/curator/questions").param("status", "closed"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tab", "closed"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void unknownTabShowsAllQuestions() throws Exception {
        when(supportService.getCuratorThreads(curator, null, 0, 20)).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/curator/questions").param("status", "everything"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tab", "all"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void questionPageShowsThread() throws Exception {
        SupportThread thread = new SupportThread();
        when(supportService.getForUser(15L, curator)).thenReturn(thread);

        mockMvc.perform(get("/curator/questions/15"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/question"))
                .andExpect(model().attribute("thread", thread));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void unknownQuestionGives404() throws Exception {
        when(supportService.getForUser(99L, curator))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос не найден"));

        mockMvc.perform(get("/curator/questions/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void foreignQuestionGives403() throws Exception {
        when(supportService.getForUser(16L, curator))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этому вопросу"));

        mockMvc.perform(get("/curator/questions/16"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void replyRedirectsToQuestion() throws Exception {
        mockMvc.perform(post("/curator/questions/15").param("text", "Ответ куратора").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/questions/15"))
                .andExpect(flash().attributeCount(0));

        verify(supportService).reply(15L, curator, "Ответ куратора");
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void emptyReplyShowsError() throws Exception {
        doThrow(new IllegalArgumentException("Сообщение не может быть пустым"))
                .when(supportService).reply(15L, curator, " ");

        mockMvc.perform(post("/curator/questions/15").param("text", " ").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/questions/15"))
                .andExpect(flash().attribute("replyError", "Сообщение не может быть пустым"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void replyToForeignQuestionGives403() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(supportService).reply(16L, curator, "Ответ");

        mockMvc.perform(post("/curator/questions/16").param("text", "Ответ").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void replyWithoutCsrfGets403() throws Exception {
        mockMvc.perform(post("/curator/questions/15").param("text", "Ответ"))
                .andExpect(status().isForbidden());

        verify(supportService, never()).reply(any(), any(), any());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void closeQuestion_redirectsToQuestionPage() throws Exception {
        mockMvc.perform(post("/curator/questions/15/close")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/questions/15"));

        verify(supportService).close(eq(15L), eq(curator));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void closeUnknownQuestionGives404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND)).when(supportService).close(99L, curator);

        mockMvc.perform(post("/curator/questions/99/close").with(csrf()))
                .andExpect(status().isNotFound());
    }
}

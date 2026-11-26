package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.PracticeSubmissionDetailView;
import org.test.esdp.dto.SubmissionRowView;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.service.MarkdownService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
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

@WebMvcTest(CuratorSubmissionController.class)
class CuratorSubmissionControllerTest extends ControllerTestBase {

    private User curator;

    @BeforeEach
    void setUp() {
        curator = user(2L, CURATOR);
        when(userService.getByEmail(CURATOR)).thenReturn(curator);
    }

    @MockitoBean
    private MarkdownService markdownService;

    @Test
    void guestRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/curator/submissions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentGets403() throws Exception {
        mockMvc.perform(get("/curator/submissions"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void submissionsPageDefaultsToSubmitted() throws Exception {
        when(practiceService.getSubmissionsForCurator(CURATOR, null, 0, 20)).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/curator/submissions"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/submissions"))
                .andExpect(model().attribute("selectedStatus", PracticeSubmission.ReviewStatus.SUBMITTED))
                .andExpect(model().attributeExists("page", "submissions", "statuses"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void submissionsPageFiltersByStatus() throws Exception {
        SubmissionRowView row = mock(SubmissionRowView.class);
        when(practiceService.getSubmissionsForCurator(CURATOR, PracticeSubmission.ReviewStatus.APPROVED, 2, 20))
                .thenReturn(new PageImpl<>(List.of(row)));

        mockMvc.perform(get("/curator/submissions").param("status", "APPROVED").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedStatus", PracticeSubmission.ReviewStatus.APPROVED))
                .andExpect(model().attribute("submissions", List.of(row)));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void unknownStatusGives400() throws Exception {
        mockMvc.perform(get("/curator/submissions").param("status", "WRONG"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void submissionPageShowsSubmission() throws Exception {
        PracticeSubmissionDetailView detail = mock(PracticeSubmissionDetailView.class);
        when(practiceService.getSubmissionForCurator(42L, curator)).thenReturn(detail);

        mockMvc.perform(get("/curator/submissions/42"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/submission"))
                .andExpect(model().attribute("sub", detail));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void unknownSubmissionGives404() throws Exception {
        when(practiceService.getSubmissionForCurator(99L, curator))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/curator/submissions/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void foreignSubmissionGives403() throws Exception {
        when(practiceService.getSubmissionForCurator(43L, curator))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        mockMvc.perform(get("/curator/submissions/43"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void reviewSubmission_redirectsToSubmissionsList() throws Exception {
        mockMvc.perform(post("/curator/submissions/42/review")
                        .param("decision", "APPROVED")
                        .param("feedback", "Отличная работа!")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/submissions"))
                .andExpect(flash().attribute("reviewSuccess", "Решение по заданию успешно сохранено"));

        verify(practiceService).review(eq(42L), eq(curator), eq("APPROVED"), eq("Отличная работа!"));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void revisionWithoutFeedbackShowsError() throws Exception {
        doThrow(new IllegalArgumentException("Для отправки задания на доработку комментарий куратора обязателен"))
                .when(practiceService).review(42L, curator, "REVISION_NEEDED", null);

        mockMvc.perform(post("/curator/submissions/42/review").param("decision", "REVISION_NEEDED").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/submissions/42"))
                .andExpect(flash().attribute("reviewError",
                        "Для отправки задания на доработку комментарий куратора обязателен"))
                .andExpect(flash().attribute("reviewSuccess", (Object) null));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void reviewWithoutDecisionGives400() throws Exception {
        mockMvc.perform(post("/curator/submissions/42/review").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(practiceService, never()).review(any(), any(), any(), any());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void reviewForeignSubmissionGives403() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(practiceService).review(43L, curator, "APPROVED", null);

        mockMvc.perform(post("/curator/submissions/43/review").param("decision", "APPROVED").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void reviewWithoutCsrfGets403() throws Exception {
        mockMvc.perform(post("/curator/submissions/42/review").param("decision", "APPROVED"))
                .andExpect(status().isForbidden());

        verify(practiceService, never()).review(any(), any(), any(), any());
    }
}

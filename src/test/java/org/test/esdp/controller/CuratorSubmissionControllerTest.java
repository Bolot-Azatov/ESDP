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
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CuratorSubmissionController.class)
@Import(SecurityConfig.class)
class CuratorSubmissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PracticeService practiceService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private MarkdownService markdownService;

    @Test
    @WithMockUser(username = "curator@test.local", roles = "CURATOR")
    void reviewSubmission_redirectsToSubmissionsList() throws Exception {
        User curator = new User();
        curator.setId(2L);
        curator.setEmail("curator@test.local");

        when(userService.getByEmail("curator@test.local")).thenReturn(curator);

        mockMvc.perform(post("/curator/submissions/42/review")
                        .param("decision", "APPROVED")
                        .param("feedback", "Отличная работа!")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/submissions"));

        verify(practiceService).review(eq(42L), eq(curator), eq("APPROVED"), eq("Отличная работа!"));
    }
}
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
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.UserService;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CuratorQuestionController.class)
@Import(SecurityConfig.class)
class CuratorQuestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupportService supportService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    protected PracticeService practiceService;

    @Test
    @WithMockUser(username = "curator@test.local", roles = "CURATOR")
    void closeQuestion_redirectsToQuestionPage() throws Exception {
        User curator = new User();
        curator.setId(2L);
        curator.setEmail("curator@test.local");

        when(userService.getByEmail("curator@test.local")).thenReturn(curator);

        mockMvc.perform(post("/curator/questions/15/close")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/curator/questions/15"));

        verify(supportService).close(eq(15L), eq(curator));
    }
}
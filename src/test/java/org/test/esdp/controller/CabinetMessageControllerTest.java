package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.SupportService;
import org.test.esdp.service.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CabinetMessageController.class)
@Import(SecurityConfig.class)
class CabinetMessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupportService supportService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PracticeService practiceService;

    @Test
    @WithMockUser(username = "student@test.local", roles = "STUDENT")
    void replyToThread_redirectsToThread() throws Exception {
        User student = new User();
        student.setId(1L);
        student.setEmail("student@test.local");

        when(userService.getByEmail("student@test.local")).thenReturn(student);

        mockMvc.perform(post("/cabinet/messages/10")
                        .param("text", "Мой ответ куратору")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cabinet/messages/10"));

        verify(supportService).reply(eq(10L), eq(student), eq("Мой ответ куратору"));
    }
}
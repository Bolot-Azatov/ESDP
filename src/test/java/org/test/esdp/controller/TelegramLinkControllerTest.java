package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.User;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

import java.util.Optional;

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

@WebMvcTest(controllers = TelegramLinkController.class)
class TelegramLinkControllerTest extends ControllerTestBase {

    @MockitoBean
    private TelegramBotService bot;
    @MockitoBean
    private TelegramLinkService linkService;

    private User student;
    private User curator;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        student.setRole(User.Role.STUDENT);
        curator = user(2L, CURATOR);
        curator.setRole(User.Role.CURATOR);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(userService.getByEmail(CURATOR)).thenReturn(curator);
    }

    @Test
    void guestCannotLink() throws Exception {
        mockMvc.perform(post("/telegram/link").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(linkService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void linkOpensBot() throws Exception {
        when(linkService.createLink(student)).thenReturn(Optional.of("https://t.me/brain_bot?start=abc"));

        mockMvc.perform(post("/telegram/link").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("https://t.me/brain_bot?start=abc"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentReturnsToProfileWhenTelegramIsDown() throws Exception {
        when(linkService.createLink(student)).thenReturn(Optional.empty());

        mockMvc.perform(post("/telegram/link").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/profile"))
                .andExpect(flash().attribute("telegramUnavailable", true));
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorUnlinkReturnsToCuratorSettings() throws Exception {
        mockMvc.perform(post("/telegram/unlink").with(csrf()))
                .andExpect(redirectedUrl("/curator/telegram"))
                .andExpect(flash().attribute("telegramUnlinked", true));

        verify(linkService).unlink(curator);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void unlinkWithoutCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/telegram/unlink"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(linkService);
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorSettingsShowLinkState() throws Exception {
        curator.setTelegramChatId(42L);
        when(bot.isEnabled()).thenReturn(true);

        mockMvc.perform(get("/curator/telegram"))
                .andExpect(status().isOk())
                .andExpect(view().name("curator/telegram"))
                .andExpect(model().attribute("telegramEnabled", true))
                .andExpect(model().attribute("telegramLinked", true));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentCannotOpenCuratorSettings() throws Exception {
        mockMvc.perform(get("/curator/telegram"))
                .andExpect(status().isForbidden());
    }
}

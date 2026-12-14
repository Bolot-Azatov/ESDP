package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.service.FeedbackService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(controllers = ContactController.class)
class ContactControllerTest extends ControllerTestBase {

    @MockitoBean
    private FeedbackService feedbackService;



    @Test
    void guestSeesContactForm() throws Exception {
        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts"))
                .andExpect(model().attributeExists("feedbackForm"));
    }

    @Test
    void validMessageIsSaved() throws Exception {
        mockMvc.perform(post("/contacts").with(csrf())
                        .param("name", "Гульмира")
                        .param("email", "gulmira@test.com")
                        .param("message", "Хочу узнать о курсе"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andExpect(flash().attribute("feedbackSent", true));

        ArgumentCaptor<FeedbackForm> captor = ArgumentCaptor.forClass(FeedbackForm.class);
        verify(feedbackService).save(captor.capture());
        assertEquals("gulmira@test.com", captor.getValue().getEmail());
    }

    @Test
    void invalidMessageReturnsForm() throws Exception {
        mockMvc.perform(post("/contacts").with(csrf())
                        .param("name", "")
                        .param("email", "wrong")
                        .param("message", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts"))
                .andExpect(model().attributeHasFieldErrors("feedbackForm", "name", "email", "message"));

        verify(feedbackService, never()).save(any());
    }

    @Test
    void messageWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/contacts").param("name", "Гульмира"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rateLimitRunsBeforeCaptcha() throws Exception {
        doThrow(new RateLimitExceededException(90))
                .when(rateLimitService).acquireAll(any(RateLimitService.Rule[].class));

        mockMvc.perform(post("/contacts").with(csrf())
                        .param("name", "Гульмира")
                        .param("email", "gulmira@test.com")
                        .param("message", "Хочу узнать о курсе"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "90"));

        verify(captchaService, never()).rejects(any());
    }

    @Test
    void messageWithoutCaptchaIsNotSaved() throws Exception {
        when(captchaService.rejects(any())).thenReturn(true);

        mockMvc.perform(post("/contacts").with(csrf())
                        .param("name", "Гульмира")
                        .param("email", "gulmira@test.com")
                        .param("message", "Хочу узнать о курсе"))
                .andExpect(view().name("contacts"))
                .andExpect(model().attribute("captchaError", true));

        verify(feedbackService, never()).save(any());
    }
}

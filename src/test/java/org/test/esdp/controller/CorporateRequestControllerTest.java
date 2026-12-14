package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.service.CorporateRequestService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(controllers = CorporateRequestController.class)
class CorporateRequestControllerTest extends ControllerTestBase {

    @MockitoBean
    private CorporateRequestService corporateRequestService;


    @Test
    void validRequestIsSaved() throws Exception {
        mockMvc.perform(post("/corporate-request").with(csrf())
                        .param("companyName", "ОсОО Тест")
                        .param("contactName", "Азамат")
                        .param("email", "hr@test.kg")
                        .param("employeesCount", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/#corporate"))
                .andExpect(flash().attribute("corporateSent", true));

        verify(corporateRequestService).createRequest(any(CorporateRequestForm.class));
    }

    @Test
    void invalidRequestReturnsErrorsToHome() throws Exception {
        mockMvc.perform(post("/corporate-request").with(csrf())
                        .param("companyName", "")
                        .param("email", "wrong")
                        .param("employeesCount", "-1"))
                .andExpect(redirectedUrl("/#corporate"))
                .andExpect(flash().attributeExists("corporateRequestForm",
                        "org.springframework.validation.BindingResult.corporateRequestForm"))
                .andExpect(flash().attributeCount(2));

        verify(corporateRequestService, never()).createRequest(any());
    }

    @Test
    void requestWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/corporate-request").param("companyName", "ОсОО Тест"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rateLimitRunsBeforeCaptcha() throws Exception {
        doThrow(new RateLimitExceededException(90))
                .when(rateLimitService).acquireAll(any(RateLimitService.Rule[].class));

        mockMvc.perform(post("/corporate-request").with(csrf())
                        .param("companyName", "ОсОО Тест")
                        .param("contactName", "Азамат")
                        .param("email", "hr@test.kg")
                        .param("employeesCount", "25"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "90"));

        verify(captchaService, never()).rejects(any());
    }

    @Test
    void requestWithoutCaptchaIsNotSaved() throws Exception {
        when(captchaService.rejects(any())).thenReturn(true);

        mockMvc.perform(post("/corporate-request").with(csrf())
                        .param("companyName", "ОсОО Тест")
                        .param("contactName", "Азамат")
                        .param("email", "hr@test.kg")
                        .param("employeesCount", "25"))
                .andExpect(redirectedUrl("/#corporate"))
                .andExpect(flash().attribute("captchaError", true));

        verify(corporateRequestService, never()).createRequest(any());
    }
}

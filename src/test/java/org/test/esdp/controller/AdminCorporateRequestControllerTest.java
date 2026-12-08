package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.test.esdp.config.SecurityConfig;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.CorporateRequestService;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;


import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(AdminCorporateRequestController.class)
@Import(SecurityConfig.class)
class AdminCorporateRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CorporateRequestService corporateRequestService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private PracticeService practiceService;
    @MockitoBean
    private CuratorDashboardService curatorDashboardService;

    @MockitoBean
    protected RateLimitService rateLimitService;
    @MockitoBean
    protected CaptchaService captchaService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void requestsPageReturnsViewWithAttributes() throws Exception {
        when(corporateRequestService.getRequests(any(), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/admin/corporate-requests"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/corporate-requests"))
                .andExpect(model().attributeExists("page", "requests", "statuses"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatusSuccessRedirectsWithFlash() throws Exception {
        mockMvc.perform(post("/admin/corporate-requests/5/status")
                        .param("newStatus", "IN_PROGRESS")
                        .param("page", "0")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/corporate-requests?page=0"))
                .andExpect(flash().attribute("corporateSuccess", "admin.corporate.statusUpdated"))
                .andExpect(flash().attribute("requestNumber", "5"));

        verify(corporateRequestService).updateStatus(5L, CorporateRequest.Status.IN_PROGRESS);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStatusFailureRedirectsWithErrorFlash() throws Exception {
        doThrow(new IllegalArgumentException("Недопустимый переход"))
                .when(corporateRequestService).updateStatus(5L, CorporateRequest.Status.DONE);

        mockMvc.perform(post("/admin/corporate-requests/5/status")
                        .param("newStatus", "DONE")
                        .param("page", "1")
                        .param("status", "NEW")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/corporate-requests?page=1&status=NEW"))
                .andExpect(flash().attribute("corporateError", "admin.corporate.statusError"));
    }
}
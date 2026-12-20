package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.RefundGraceView;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.Order;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.service.RefundRequestService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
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

@WebMvcTest(controllers = AdminRefundRequestController.class)
class AdminRefundRequestControllerTest extends ControllerTestBase {

    @MockitoBean
    private RefundRequestService refundRequestService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotOpenRefundRequests() throws Exception {
        mockMvc.perform(get("/admin/refund-requests"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(refundRequestService);
    }

    @Test
    @WithMockUser(username = CURATOR, roles = "CURATOR")
    void curatorCannotApproveRequest() throws Exception {
        mockMvc.perform(post("/admin/refund-requests/5/approve").with(csrf()))
                .andExpect(status().isForbidden());
        verify(refundRequestService, never()).approve(any(), any(), any());
    }

    @Test
    void guestIsSentToLogin() throws Exception {
        mockMvc.perform(get("/admin/refund-requests"))
                .andExpect(status().is3xxRedirection());
        verifyNoInteractions(refundRequestService);
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void requestsAreFilteredByStatus() throws Exception {
        RefundRequest request = new RefundRequest();
        Page<RefundRequest> page = new PageImpl<>(List.of(request));
        when(refundRequestService.getPage(RefundRequest.Status.NEW, 1, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/refund-requests").param("status", "NEW").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/refund-requests"))
                .andExpect(model().attribute("requests", List.of(request)))
                .andExpect(model().attribute("selectedStatus", RefundRequest.Status.NEW))
                .andExpect(model().attribute("statuses", RefundRequest.Status.values()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void requestPageShowsGraceHint() throws Exception {
        Order order = Order.builder().build();
        RefundRequest request = RefundRequest.builder().order(order).build();
        RefundGraceView grace = new RefundGraceView(2, 5, 7, 10, true, true);
        when(refundRequestService.get(5L)).thenReturn(request);
        when(refundRequestService.checkGrace(order)).thenReturn(grace);
        when(refundRequestService.getHistory(order)).thenReturn(List.of(request));

        mockMvc.perform(get("/admin/refund-requests/5"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/refund-request"))
                .andExpect(model().attribute("refund", request))
                .andExpect(model().attribute("grace", grace));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminApprovesRequest() throws Exception {
        User admin = user(9L, ADMIN);
        when(userService.getByEmail(ADMIN)).thenReturn(admin);

        mockMvc.perform(post("/admin/refund-requests/5/approve").param("comment", "Вернём").with(csrf()))
                .andExpect(redirectedUrl("/admin/refund-requests/5"))
                .andExpect(flash().attribute("refundReviewed", "admin.refund.approved"));

        verify(refundRequestService).approve(5L, admin, "Вернём");
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void rejectWithoutCommentShowsError() throws Exception {
        User admin = user(9L, ADMIN);
        when(userService.getByEmail(ADMIN)).thenReturn(admin);
        doThrow(new RefundRequestException("admin.refund.error.commentRequired"))
                .when(refundRequestService).reject(5L, admin, "");

        mockMvc.perform(post("/admin/refund-requests/5/reject").param("comment", "").with(csrf()))
                .andExpect(redirectedUrl("/admin/refund-requests/5"))
                .andExpect(flash().attribute("refundReviewError", "admin.refund.error.commentRequired"))
                .andExpect(flash().attributeCount(2));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void listUsesFirstPageByDefault() throws Exception {
        when(refundRequestService.getPage(null, 0, 20)).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/admin/refund-requests"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("selectedStatus"));

        verify(refundRequestService).getPage(null, 0, 20);
        verify(refundRequestService, never()).getPage(any(RefundRequest.Status.class), anyInt(), anyInt());
    }
}

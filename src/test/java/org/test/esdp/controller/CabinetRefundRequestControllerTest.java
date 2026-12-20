package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.Order;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.service.RefundRequestService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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

@WebMvcTest(controllers = CabinetRefundRequestController.class)
@WithMockUser(username = ControllerTestBase.STUDENT, roles = "STUDENT")
class CabinetRefundRequestControllerTest extends ControllerTestBase {

    @MockitoBean
    private RefundRequestService refundRequestService;

    private User student;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
    }

    @Test
    void studentSeesRefundPageOfOwnOrder() throws Exception {
        Order order = Order.builder().user(student).build();
        List<RefundRequest> history = List.of(new RefundRequest());
        when(refundRequestService.getOwnOrder(student, 7L)).thenReturn(order);
        when(refundRequestService.getHistory(order)).thenReturn(history);
        when(refundRequestService.canRequest(order, history)).thenReturn(false);

        mockMvc.perform(get("/cabinet/orders/7/refund"))
                .andExpect(status().isOk())
                .andExpect(view().name("cabinet/refund-request"))
                .andExpect(model().attribute("order", order))
                .andExpect(model().attribute("requests", history))
                .andExpect(model().attribute("canRequest", false));
    }

    @Test
    void foreignOrderIsNotFound() throws Exception {
        when(refundRequestService.getOwnOrder(student, 7L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        mockMvc.perform(get("/cabinet/orders/7/refund"))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentSendsRequest() throws Exception {
        mockMvc.perform(post("/cabinet/orders/7/refund").param("reason", "Курс не подошёл").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders/7/refund"))
                .andExpect(flash().attribute("refundSent", true));

        verify(refundRequestService).create(student, 7L, "Курс не подошёл");
    }

    @Test
    void secondRequestShowsErrorAndKeepsReason() throws Exception {
        doThrow(new RefundRequestException("cabinet.refund.error.active"))
                .when(refundRequestService).create(student, 7L, "Ещё раз");

        mockMvc.perform(post("/cabinet/orders/7/refund").param("reason", "Ещё раз").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders/7/refund"))
                .andExpect(flash().attribute("refundError", "cabinet.refund.error.active"))
                .andExpect(flash().attribute("refundReason", "Ещё раз"));
    }

    @Test
    void requestWithoutCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/cabinet/orders/7/refund").param("reason", "Причина"))
                .andExpect(status().isForbidden());

        verify(refundRequestService, never()).create(any(), any(), any());
    }
}

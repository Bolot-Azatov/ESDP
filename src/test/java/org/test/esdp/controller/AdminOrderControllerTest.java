package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.RefundService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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

@WebMvcTest(controllers = AdminOrderController.class)
class AdminOrderControllerTest extends ControllerTestBase {

    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private OrderEventService orderEventService;
    @MockitoBean
    private RefundService refundService;

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotMarkOrderPaid() throws Exception {
        mockMvc.perform(post("/admin/orders/3/paid").with(csrf()))
                .andExpect(status().isForbidden());

        verify(orderService, never()).markPaid(anyLong());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void ordersAreFilteredByStatus() throws Exception {
        Order order = Order.builder().build();
        Page<Order> page = new PageImpl<>(List.of(order));
        when(orderService.findPage(Order.OrderStatus.PENDING, 1, 20)).thenReturn(page);

        mockMvc.perform(get("/admin/orders").param("status", "PENDING").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/orders"))
                .andExpect(model().attribute("orders", List.of(order)))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("selectedStatus", Order.OrderStatus.PENDING))
                .andExpect(model().attribute("statuses", Order.OrderStatus.values()));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void orderHistoryIsShown() throws Exception {
        Order order = Order.builder().build();
        List<OrderEvent> events = List.of(new OrderEvent());
        when(orderService.getOrder(3L)).thenReturn(order);
        when(orderEventService.getHistory(3L)).thenReturn(events);

        mockMvc.perform(get("/admin/orders/3"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/order-history"))
                .andExpect(model().attribute("order", order))
                .andExpect(model().attribute("events", events));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void unknownOrderGets404() throws Exception {
        when(orderService.getOrder(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/admin/orders/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void orderIsMarkedPaidAndFilterIsKept() throws Exception {
        when(orderService.markPaid(3L)).thenReturn(true);

        mockMvc.perform(post("/admin/orders/3/paid").with(csrf()).param("status", "PENDING").param("page", "2"))
                .andExpect(redirectedUrl("/admin/orders?status=PENDING&page=2"))
                .andExpect(flash().attributeExists("orderPaidSuccess"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void alreadyProcessedOrderShowsError() throws Exception {
        when(orderService.markPaid(3L)).thenReturn(false);

        mockMvc.perform(post("/admin/orders/3/paid").with(csrf()))
                .andExpect(redirectedUrl("/admin/orders"))
                .andExpect(flash().attributeExists("orderError"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void orderIsCancelled() throws Exception {
        when(orderService.cancel(3L)).thenReturn(true);

        mockMvc.perform(post("/admin/orders/3/cancel").with(csrf()).param("page", "1"))
                .andExpect(redirectedUrl("/admin/orders?page=1"))
                .andExpect(flash().attributeExists("orderCancelSuccess"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void cancelOfProcessedOrderShowsError() throws Exception {
        when(orderService.cancel(3L)).thenReturn(false);

        mockMvc.perform(post("/admin/orders/3/cancel").with(csrf()).param("status", "PAID"))
                .andExpect(redirectedUrl("/admin/orders?status=PAID"))
                .andExpect(flash().attributeExists("orderError"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void adminRefundsPaidOrder() throws Exception {
        when(refundService.refund(5L, new BigDecimal("1500.00"), "Передумал")).thenReturn(RefundService.Result.DONE);

        mockMvc.perform(post("/admin/orders/5/refund").with(csrf())
                        .param("amount", "1500.00")
                        .param("reason", "Передумал"))
                .andExpect(redirectedUrl("/admin/orders/5"))
                .andExpect(flash().attributeExists("orderRefundSuccess"));
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    void refundErrorIsShownToAdmin() throws Exception {
        when(refundService.refund(5L, new BigDecimal("2000.00"), "Причина")).thenReturn(RefundService.Result.WRONG_AMOUNT);

        mockMvc.perform(post("/admin/orders/5/refund").with(csrf())
                        .param("amount", "2000.00")
                        .param("reason", "Причина"))
                .andExpect(redirectedUrl("/admin/orders/5"))
                .andExpect(flash().attributeExists("orderError"));
    }

    @Test
    @WithMockUser(username = STUDENT, roles = "STUDENT")
    void studentCannotRefundOrder() throws Exception {
        mockMvc.perform(post("/admin/orders/5/refund").with(csrf()).param("reason", "Хочу деньги"))
                .andExpect(status().isForbidden());

        verify(refundService, never()).refund(anyLong(), any(), any());
    }
}

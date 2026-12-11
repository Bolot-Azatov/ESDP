package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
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

@WebMvcTest(controllers = CabinetOrderController.class)
class CabinetOrderControllerTest extends ControllerTestBase {

    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private AccessService accessService;
    @MockitoBean
    private FreedomPayService freedomPayService;

    private User student;

    @BeforeEach
    void setUp() {
        student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void payButtonSendsOwnPendingOrderToGateway() throws Exception {
        Order order = order(student, Order.OrderStatus.PENDING);
        when(orderService.getOrder(7L)).thenReturn(order);
        when(freedomPayService.isEnabled()).thenReturn(true);
        when(freedomPayService.initPayment(order)).thenReturn("https://customer.freedompay.kg/pay?id=1");

        mockMvc.perform(post("/cabinet/orders/7/pay").with(csrf()))
                .andExpect(redirectedUrl("https://customer.freedompay.kg/pay?id=1"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void gatewayErrorShowsTranslatedMessage() throws Exception {
        Order order = order(student, Order.OrderStatus.PENDING);
        when(orderService.getOrder(7L)).thenReturn(order);
        when(freedomPayService.isEnabled()).thenReturn(true);
        when(freedomPayService.initPayment(order)).thenThrow(new IllegalStateException("FreedomPay error"));

        mockMvc.perform(post("/cabinet/orders/7/pay").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attribute("paymentError", "cabinet.payment.initFailed"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void someoneElsesOrderIsNotSentToGateway() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(user(2L, "other@test.local"), Order.OrderStatus.PENDING));
        when(freedomPayService.isEnabled()).thenReturn(true);

        mockMvc.perform(post("/cabinet/orders/7/pay").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders"));

        verify(freedomPayService, never()).initPayment(any());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void paidOrderIsNotSentToGatewayAgain() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(student, Order.OrderStatus.PAID));
        when(freedomPayService.isEnabled()).thenReturn(true);

        mockMvc.perform(post("/cabinet/orders/7/pay").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders"));

        verify(freedomPayService, never()).initPayment(any());
    }

    private Order order(User owner, Order.OrderStatus status) {
        Order order = Order.builder()
                .user(owner)
                .amount(new BigDecimal("1500"))
                .currency("KGS")
                .status(status)
                .build();
        order.setId(7L);
        return order;
    }

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/cabinet/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void ordersAndAccessDatesAreShown() throws Exception {
        LocalDateTime end = LocalDateTime.of(2027, 5, 1, 0, 0);
        Order order = Order.builder().build();
        Page<Order> page = new PageImpl<>(List.of(order));
        when(accessService.getAccessEndDates(student)).thenReturn(Map.of(5L, end));
        when(orderService.getUserOrders(student, 1, 20)).thenReturn(page);

        mockMvc.perform(get("/cabinet/orders").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(model().attribute("orders", List.of(order)))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("accessEndDates", Map.of("5", end)));
    }
}

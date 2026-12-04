package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.config.EmailVerifiedInterceptor;
import org.test.esdp.config.WebConfig;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.OrderService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@Import({WebConfig.class, EmailVerifiedInterceptor.class})
class OrderControllerTest extends ControllerTestBase {

    @MockitoBean
    private OrderService orderService;

    @Test
    void guestMustLogInToBuy() throws Exception {
        mockMvc.perform(post("/courses/5/buy").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(orderService, never()).create(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentCreatesOrder() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));
        when(orderService.create(student, 5L)).thenReturn(Order.builder().build());

        mockMvc.perform(post("/courses/5/buy").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attributeExists("orderCreated"));

        verify(orderService).create(student, 5L);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void unverifiedStudentIsRedirectedBeforeOrderCreation() throws Exception {
        User student = user(1L, STUDENT);
        student.setIsEmailVerified(false);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));

        mockMvc.perform(post("/courses/5/buy").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email"));

        verify(orderService, never()).create(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void controllerAlsoRejectsUnverifiedStudentWithoutInterceptorLookup() throws Exception {
        User student = user(1L, STUDENT);
        student.setIsEmailVerified(false);
        // The interceptor cannot resolve this user, so the controller must also check.
        when(userService.getByEmail(STUDENT)).thenReturn(student);

        mockMvc.perform(post("/courses/5/buy").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email"));

        verify(orderService, never()).create(any(), anyLong());
    }


    @Test
    @WithMockUser(username = STUDENT)
    void unverifiedStudentCannotOpenBuyLink() throws Exception {
        User student = user(1L, STUDENT);
        student.setIsEmailVerified(false);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));

        mockMvc.perform(get("/courses/5/buy"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/verify-email"));

        verify(orderService, never()).create(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void buyWithoutCsrfIsForbidden() throws Exception {
        mockMvc.perform(post("/courses/5/buy"))
                .andExpect(status().isForbidden());

        verify(orderService, never()).create(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void openingBuyLinkReturnsToCourse() throws Exception {
        mockMvc.perform(get("/courses/5/buy"))
                .andExpect(redirectedUrl("/courses/5"));
    }

    @Test
    void guestMustLogInToBuyProduct() throws Exception {
        mockMvc.perform(post("/products/7/buy").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(orderService, never()).createForProduct(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentCreatesProductOrder() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));
        when(orderService.createForProduct(student, 7L)).thenReturn(Order.builder().build());

        mockMvc.perform(post("/products/7/buy").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attributeExists("orderCreated"));

        verify(orderService).createForProduct(student, 7L);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void boughtProductIsNotOrderedAgain() throws Exception {
        User student = user(1L, STUDENT);
        when(userService.getByEmail(STUDENT)).thenReturn(student);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));
        when(orderService.hasPaidProduct(student, 7L)).thenReturn(true);

        mockMvc.perform(post("/products/7/buy").with(csrf()))
                .andExpect(redirectedUrl("/cabinet/materials"));

        verify(orderService, never()).createForProduct(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void studentWithoutVerifiedEmailCannotBuyProduct() throws Exception {
        User student = user(1L, STUDENT);
        student.setIsEmailVerified(false);
        when(userRepository.findByEmail(STUDENT)).thenReturn(Optional.of(student));

        mockMvc.perform(post("/products/7/buy").with(csrf()))
                .andExpect(redirectedUrl("/verify-email"));

        verify(orderService, never()).createForProduct(any(), anyLong());
    }

    @Test
    @WithMockUser(username = STUDENT)
    void openingProductBuyLinkReturnsToProduct() throws Exception {
        mockMvc.perform(get("/products/7/buy"))
                .andExpect(redirectedUrl("/products/7"));
    }
}

package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final ObjectProvider<FreedomPayService> freedomPayServiceProvider;

    @PostMapping("/courses/{id}/buy")
    public String buyCourse(@PathVariable Long id,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        if (!Boolean.TRUE.equals(user.getIsEmailVerified())) {
            return "redirect:/verify-email";
        }

        Order order = orderService.create(user, id);
        return redirectToPaymentOrOrders(order, redirectAttributes);
    }

    @GetMapping("/courses/{id}/buy")
    public String redirectToCourse(@PathVariable Long id) {
        return "redirect:/courses/" + id;
    }

    @PostMapping("/products/{id}/buy")
    public String buyProduct(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        if (orderService.hasPaidProduct(user, id)) {
            return "redirect:/cabinet/materials";
        }
        Order order = orderService.createForProduct(user, id);
        return redirectToPaymentOrOrders(order, redirectAttributes);
    }

    @GetMapping("/products/{id}/buy")
    public String redirectToProduct(@PathVariable Long id) {
        return "redirect:/products/" + id;
    }

    private String redirectToPaymentOrOrders(Order order, RedirectAttributes redirectAttributes) {
        FreedomPayService freedomPayService = freedomPayServiceProvider.getIfAvailable();
        if (freedomPayService != null && freedomPayService.isEnabled()) {
            if (order.getAmount() != null && order.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                orderService.markPaid(order.getId());
                redirectAttributes.addFlashAttribute("paymentSuccess", "Доступ открыт!");
                return "redirect:/cabinet/orders";
            }
            try {
                String redirectUrl = freedomPayService.initPayment(order);
                return "redirect:" + redirectUrl;
            } catch (Exception e) {
                log.error("Не удалось инициировать оплату заказа #{}: {}", order.getId(), e.getMessage());
                redirectAttributes.addFlashAttribute("paymentError", "Не удалось перейти к оплате. Попробуйте ещё раз в списке заказов.");
                return "redirect:/cabinet/orders";
            }
        }
        redirectAttributes.addFlashAttribute("orderCreated", "Заказ создан и ожидает оплаты");
        return "redirect:/cabinet/orders";
    }
}
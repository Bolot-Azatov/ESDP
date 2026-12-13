package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CabinetOrderController {

    private static final int PAGE_SIZE = 20;

    private final OrderService orderService;
    private final AccessService accessService;
    private final UserService userService;
    private final ObjectProvider<FreedomPayService> freedomPayServiceProvider;

    @GetMapping("/cabinet/orders")
    public String myOrders(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        Map<String, LocalDateTime> accessEndDates = accessService.getAccessEndDates(user).entrySet().stream()
                .collect(Collectors.toMap(entry -> String.valueOf(entry.getKey()), Map.Entry::getValue));

        Page<Order> ordersPage = orderService.getUserOrders(user, page, PAGE_SIZE);
        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("page", ordersPage);
        model.addAttribute("accessEndDates", accessEndDates);

        FreedomPayService freedomPayService = freedomPayServiceProvider.getIfAvailable();
        model.addAttribute("freedomPayEnabled", freedomPayService != null && freedomPayService.isEnabled());

        return "orders";
    }

    @PostMapping("/cabinet/orders/{id}/pay")
    public String payOrder(@PathVariable Long id,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        Order order = orderService.getOrder(id);
        if (order.getUser() == null
                || !order.getUser().getId().equals(user.getId())
                || order.getStatus() != Order.OrderStatus.PENDING) {
            return "redirect:/cabinet/orders";
        }

        FreedomPayService freedomPayService = freedomPayServiceProvider.getIfAvailable();
        if (freedomPayService != null && freedomPayService.isEnabled()) {
            if (order.getAmount() != null && order.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                orderService.markPaid(order.getId());
                redirectAttributes.addFlashAttribute("paymentSuccess", "cabinet.payment.free");
                return "redirect:/cabinet/orders";
            }
            try {
                return "redirect:" + freedomPayService.initPayment(order);
            } catch (Exception e) {
                log.error("Не удалось инициировать повторную оплату заказа #{}: {}", order.getId(), e.getMessage());
                redirectAttributes.addFlashAttribute("paymentError", "cabinet.payment.initFailed");
            }
        }
        return "redirect:/cabinet/orders";
    }
}
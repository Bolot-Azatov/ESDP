package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Order;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.RefundService;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AdminOrderController {

    private static final int PAGE_SIZE = 20;

    private final OrderService orderService;
    private final OrderEventService orderEventService;
    private final RefundService refundService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/orders")
    public String orders(
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Page<Order> ordersPage = orderService.findPage(status, page, PAGE_SIZE);
        model.addAttribute("page", ordersPage);
        model.addAttribute("orders", ordersPage.getContent());
        model.addAttribute("statuses", Order.OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String orderHistory(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrder(id));
        model.addAttribute("events", orderEventService.getHistory(id));
        return "admin/order-history";
    }

    @PostMapping("/admin/orders/{id}/paid")
    public String markPaid(
            @PathVariable Long id,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            RedirectAttributes redirectAttributes
    ) {
        if (orderService.markPaid(id)) {
            redirectAttributes.addFlashAttribute("orderPaidSuccess", messages.getMessage("admin.orders.paid", new Object[]{String.valueOf(id)}));
        } else {
            redirectAttributes.addFlashAttribute("orderError", messages.getMessage("admin.orders.error.processed", new Object[]{String.valueOf(id)}));
        }
        return redirectToOrders(status, page);
    }

    @PostMapping("/admin/orders/{id}/cancel")
    public String cancel(
            @PathVariable Long id,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            RedirectAttributes redirectAttributes
    ) {
        if (orderService.cancel(id)) {
            redirectAttributes.addFlashAttribute("orderCancelSuccess", messages.getMessage("admin.orders.cancelled", new Object[]{String.valueOf(id)}));
        } else {
            redirectAttributes.addFlashAttribute("orderError", messages.getMessage("admin.orders.error.processed", new Object[]{String.valueOf(id)}));
        }
        return redirectToOrders(status, page);
    }

    @PostMapping("/admin/orders/{id}/refund")
    public String refund(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal amount,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes
    ) {
        RefundService.Result result = refundService.refund(id, amount, reason);
        if (result == RefundService.Result.DONE) {
            redirectAttributes.addFlashAttribute("orderRefundSuccess", messages.getMessage("admin.orders.refunded", new Object[]{String.valueOf(id)}));
        } else {
            redirectAttributes.addFlashAttribute("orderError", messages.getMessage("admin.order.refund.error." + result.name(), new Object[]{String.valueOf(id)}));
        }
        return "redirect:/admin/orders/" + id;
    }

    private String redirectToOrders(Order.OrderStatus status, int page) {
        StringBuilder url = new StringBuilder("redirect:/admin/orders");
        if (status != null) {
            url.append("?status=").append(status.name());
        }
        if (page > 0) {
            url.append(status != null ? "&" : "?").append("page=").append(page);
        }
        return url.toString();
    }
}

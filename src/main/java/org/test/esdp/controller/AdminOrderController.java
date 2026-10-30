package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AdminOrderController {

    private final OrderService orderService;
    private final OrderEventService orderEventService;

    @GetMapping("/admin/orders")
    public String orders(@RequestParam(required = false) Order.OrderStatus status, Model model) {
        List<Order> orders = status == null ? orderService.findAll() : orderService.findByStatus(status);
        model.addAttribute("orders", orders);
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
            RedirectAttributes redirectAttributes
    ) {
        orderService.markPaid(id);
        redirectAttributes.addFlashAttribute("orderPaidSuccess", "Заказ #" + id + " отмечен оплаченным, доступ выдан");
        return redirectToOrders(status);
    }

    @PostMapping("/admin/orders/{id}/cancel")
    public String cancel(
            @PathVariable Long id,
            @RequestParam(required = false) Order.OrderStatus status,
            RedirectAttributes redirectAttributes
    ) {
        if (orderService.cancel(id)) {
            redirectAttributes.addFlashAttribute("orderCancelSuccess", "Заказ #" + id + " отменён, доступ не выдаётся");
        } else {
            redirectAttributes.addFlashAttribute("orderError", "Заказ #" + id + " уже обработан, отменить можно только заказ, который ждёт оплаты");
        }
        return redirectToOrders(status);
    }

    private String redirectToOrders(Order.OrderStatus status) {
        if (status == null) {
            return "redirect:/admin/orders";
        }
        return "redirect:/admin/orders?status=" + status.name();
    }
}

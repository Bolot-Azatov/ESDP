package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.service.OrderService;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping("/admin/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "admin/orders";
    }

    @PostMapping("/admin/orders/{id}/paid")
    public String markPaid(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.markPaid(id);
        redirectAttributes.addFlashAttribute("orderPaidSuccess", "Заказ #" + id + " отмечен оплаченным, доступ выдан");
        return "redirect:/admin/orders";
    }
}
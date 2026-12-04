package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping("/courses/{id}/buy")
    public String buyCourse(@PathVariable Long id,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        if (!Boolean.TRUE.equals(user.getIsEmailVerified())) {
            return "redirect:/verify-email";
        }

        Order order = orderService.create(user, id);

        redirectAttributes.addFlashAttribute("orderCreated", "Заказ создан и ожидает оплаты");
        return "redirect:/cabinet/orders";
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
        orderService.createForProduct(user, id);

        redirectAttributes.addFlashAttribute("orderCreated", "Заказ создан и ожидает оплаты");
        return "redirect:/cabinet/orders";
    }

    @GetMapping("/products/{id}/buy")
    public String redirectToProduct(@PathVariable Long id) {
        return "redirect:/products/" + id;
    }
}
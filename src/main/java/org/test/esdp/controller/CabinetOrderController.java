package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CabinetOrderController {

    private final OrderService orderService;
    private final AccessService accessService;
    private final UserService userService;

    @GetMapping("/cabinet/orders")
    public String myOrders(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("orders", orderService.getUserOrders(user));
        model.addAttribute("accessEndDates", accessService.getAccessEndDates(user));

        return "orders";
    }
}
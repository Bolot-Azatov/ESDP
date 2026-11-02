package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class CabinetOrderController {

    private static final int PAGE_SIZE = 20;

    private final OrderService orderService;
    private final AccessService accessService;
    private final UserService userService;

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

        return "orders";
    }
}
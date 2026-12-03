package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.model.User;
import org.test.esdp.service.MaterialService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CabinetMaterialController {

    private final MaterialService materialService;
    private final UserService userService;
    private final OrderService orderService;

    @GetMapping("/cabinet/materials")
    public String materials(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("materials", materialService.getMaterialsForUser(user));
        model.addAttribute("products", orderService.getPaidProducts(user));
        return "cabinet/materials";
    }
}
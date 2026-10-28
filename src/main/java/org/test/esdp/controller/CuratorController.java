package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.model.User;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CuratorController {

    private final CuratorDashboardService curatorDashboardService;
    private final UserService userService;

    @GetMapping("/curator")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("dashboard", curatorDashboardService.getDashboard(user));
        return "curator/dashboard";
    }
}
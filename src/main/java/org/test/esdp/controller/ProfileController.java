package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.service.UserService;
import org.test.esdp.model.User;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping("/cabinet/profile")
    public String profile(Authentication authentication, Model model) {

        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("profileUser", user);

        return "profile/profile";
    }
}
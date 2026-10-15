package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.ProfileForm;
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

        ProfileForm profileForm = new ProfileForm();
        profileForm.setName(user.getFirstName());
        profileForm.setLastName(user.getLastName());
        profileForm.setPhone(user.getPhone());

        model.addAttribute("profileForm", profileForm);

        return "profile/profile";
    }

    @GetMapping("/cabinet")
    public String cabinet() {
        return "redirect:/cabinet/profile";
    }
}
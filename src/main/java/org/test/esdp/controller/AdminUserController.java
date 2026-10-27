package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.UserAdminView;
import org.test.esdp.exception.SelfBlockException;
import org.test.esdp.exception.SelfRoleChangeException;
import org.test.esdp.model.User;
import org.test.esdp.service.AdminUserService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping("/admin/users")
    public String users(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) User.Role role,
            Model model
    ) {
        List<UserAdminView> users = adminUserService.findUsers(q, role);

        model.addAttribute("users", users);
        model.addAttribute("q", q != null ? q.trim() : "");
        model.addAttribute("selectedRole", role);
        model.addAttribute("roles", User.Role.values());

        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String changeRole(
            @PathVariable Long id,
            @RequestParam User.Role role,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        try{
            adminUserService.changeRole(id, role, authentication.getName());
            redirectAttributes.addFlashAttribute("userRoleUpdated", "Роль пользователя успешно изменена");
        } catch (SelfRoleChangeException ex) {
            redirectAttributes.addFlashAttribute("UserRoleError", ex.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/toggle-active")
    public String toggleActive(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes

    ) {

        try{
            adminUserService.toggleActive(id, authentication.getName());
            redirectAttributes.addFlashAttribute("userStatusUpdated", "Статус пользователя успешно обновлен");

        } catch (SelfBlockException ex) {
            redirectAttributes.addFlashAttribute("userRoleError", ex.getMessage());
        }

        return "redirect:/admin/users";
    }



}
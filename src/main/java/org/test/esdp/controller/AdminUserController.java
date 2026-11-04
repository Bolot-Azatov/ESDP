package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.data.domain.Page;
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

@Controller
@RequiredArgsConstructor
public class AdminUserController {

    private static final int PAGE_SIZE = 20;

    private final AdminUserService adminUserService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/users")
    public String users(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) User.Role role,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Page<UserAdminView> usersPage = adminUserService.findUsers(q, role, page, PAGE_SIZE);

        model.addAttribute("page", usersPage);
        model.addAttribute("users", usersPage.getContent());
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
            redirectAttributes.addFlashAttribute("userRoleUpdated", messages.getMessage("admin.users.roleChanged"));
        } catch (SelfRoleChangeException ex) {
            redirectAttributes.addFlashAttribute("userRoleError", messages.getMessage("admin.users.error.selfRole"));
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
            redirectAttributes.addFlashAttribute("userStatusUpdated", messages.getMessage("admin.users.statusChanged"));

        } catch (SelfBlockException ex) {
            redirectAttributes.addFlashAttribute("userRoleError", messages.getMessage("admin.users.error.selfBlock"));
        }

        return "redirect:/admin/users";
    }

}
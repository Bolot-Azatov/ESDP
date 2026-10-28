package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.test.esdp.model.User;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.CuratorStudentService;
import org.test.esdp.service.UserService;

@Controller
@RequiredArgsConstructor
public class CuratorController {

    private final CuratorDashboardService curatorDashboardService;
    private final CuratorStudentService curatorStudentService;
    private final UserService userService;

    @GetMapping("/curator")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("dashboard", curatorDashboardService.getDashboard(user));
        return "curator/dashboard";
    }

    @GetMapping("/curator/students")
    public String students(Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("students", curatorStudentService.getStudents(user));
        model.addAttribute("isAdmin", user.getRole() == User.Role.ADMIN);
        return "curator/students";
    }

    @GetMapping("/curator/students/{enrollmentId}")
    public String studentCard(@PathVariable Long enrollmentId, Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        model.addAttribute("card", curatorStudentService.getStudentCard(user, enrollmentId));
        return "curator/student-card";
    }
}
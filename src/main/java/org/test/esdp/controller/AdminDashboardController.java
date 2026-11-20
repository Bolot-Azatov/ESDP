package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.service.AdminDashboardService;
import org.test.esdp.service.RevenueService;

@Controller
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final RevenueService revenueService;

    @GetMapping("/admin")
    public String dashboard(Model model) {

        model.addAttribute(
                "stats",
                adminDashboardService.getStats()
        );

        model.addAttribute(
                "monthComparison",
                revenueService.getMonthComparison()
        );

        return "admin/dashboard";
    }
}

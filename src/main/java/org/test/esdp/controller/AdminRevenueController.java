package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.service.RevenueService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminRevenueController {

    private final RevenueService revenueService;

    @GetMapping("/admin/stats/revenue")
    public String revenue(Model model) {
        List<RevenueMonthRow> months = revenueService.getMonthly();
        model.addAttribute("months", months);
        model.addAttribute("total", revenueService.getTotal(months));
        model.addAttribute("courses", revenueService.getByCourse());
        model.addAttribute("products", revenueService.getByProduct());
        return "admin/revenue";
    }
}

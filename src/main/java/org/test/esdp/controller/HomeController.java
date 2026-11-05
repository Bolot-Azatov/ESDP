package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.service.CorporateRequestService;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CorporateRequestService corporateRequestService;

    @GetMapping("/")
    public String index(Model model) {
        if (!model.containsAttribute("corporateRequestForm")) {
            model.addAttribute("corporateRequestForm", new CorporateRequestForm());
        }
        model.addAttribute("corporateCourses", corporateRequestService.getCourses());
        return "index";
    }
}
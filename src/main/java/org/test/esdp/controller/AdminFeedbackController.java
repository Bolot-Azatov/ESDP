package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.test.esdp.service.FeedbackService;

@Controller
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/admin/feedback")
    public String feedback(Model model) {
        model.addAttribute("messages", feedbackService.findAll());
        return "admin/feedback";
    }
}

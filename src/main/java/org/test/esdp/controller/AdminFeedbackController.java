package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.FeedbackMessage;
import org.test.esdp.service.FeedbackService;

@Controller
@RequiredArgsConstructor
public class AdminFeedbackController {

    private static final int PAGE_SIZE = 20;

    private final FeedbackService feedbackService;

    @GetMapping("/admin/feedback")
    public String feedback(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<FeedbackMessage> messagesPage = feedbackService.findPage(page, PAGE_SIZE);
        model.addAttribute("page", messagesPage);
        model.addAttribute("messages", messagesPage.getContent());
        return "admin/feedback";
    }
}

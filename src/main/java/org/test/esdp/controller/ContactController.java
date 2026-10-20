package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.service.FeedbackService;

@Controller
@RequiredArgsConstructor
public class ContactController {

    private final FeedbackService feedbackService;

    @GetMapping("/contacts")
    public String contacts(Model model) {

        if(!model.containsAttribute("feedbackForm")) {
            model.addAttribute("feedbackForm", new FeedbackForm());
        }

        return "contacts";
    }

    @PostMapping("/contacts")
    public String contacts(@Valid @ModelAttribute("feedbackForm") FeedbackForm form,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "contacts";
        }

        feedbackService.save(form);
        redirectAttributes.addFlashAttribute("feedbackSent", true);

        return "redirect:/contacts";

    }
}
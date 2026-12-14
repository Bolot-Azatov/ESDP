package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.FeedbackService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class ContactController {

    private final FeedbackService feedbackService;
    private final RateLimitService rateLimitService;
    private final CaptchaService captchaService;

    @GetMapping("/contacts")
    public String contacts(HttpServletRequest request, Model model) {

        request.getSession();

        CsrfToken csrf = (CsrfToken) request.getAttribute(
                CsrfToken.class.getName()
        );

        if (csrf != null) {
            csrf.getToken();
        }

        if (!model.containsAttribute("feedbackForm")) {
            model.addAttribute("feedbackForm", new FeedbackForm());
        }

        return "contacts";
    }

    @PostMapping("/contacts")
    public String contacts(
            @Valid @ModelAttribute("feedbackForm") FeedbackForm form,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {

        if (form.getHoneypot() != null
                && !form.getHoneypot().isBlank()) {

            redirectAttributes.addFlashAttribute("feedbackSent", true);

            return "redirect:/contacts";
        }

        if (result.hasErrors()) {
            return "contacts";
        }

        if (captchaService.rejects(request)) {
            model.addAttribute("captchaError", true);
            return "contacts";
        }

        try {

            rateLimitService.acquireAll(
                    new RateLimitService.Rule(
                            "contacts:ip:" + request.getRemoteAddr(),
                            5,
                            Duration.ofHours(1)
                    )
            );

        } catch (RateLimitExceededException ex) {

            response.setStatus(429);

            response.setHeader(
                    "Retry-After",
                    String.valueOf(ex.getRemainingSeconds())
            );

            model.addAttribute(
                    "rateLimitMinutes",
                    ex.getRemainingMinutes()
            );

            return "contacts";
        }

        feedbackService.save(form);

        redirectAttributes.addFlashAttribute("feedbackSent", true);

        return "redirect:/contacts";
    }
}
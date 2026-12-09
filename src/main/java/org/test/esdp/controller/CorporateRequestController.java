package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.CorporateRequestService;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class CorporateRequestController {

    private static final String FORM_NAME =
            "corporateRequestForm";

    private static final String BINDING_RESULT_KEY =
            BindingResult.MODEL_KEY_PREFIX + FORM_NAME;

    private final CorporateRequestService corporateRequestService;
    private final RateLimitService rateLimitService;
    private final CaptchaService captchaService;

    @PostMapping("/corporate-request")
    public String createRequest(
            @Valid @ModelAttribute(FORM_NAME) CorporateRequestForm form,
            BindingResult result,
            @RequestParam(defaultValue = "") String from,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {

        String redirectUrl = "redirect:/#corporate";

        if (from.equals("corporate")) {
            redirectUrl = "redirect:/corporate#request";
        }

        if (form.getHoneypot() != null
                && !form.getHoneypot().isBlank()) {

            redirectAttributes.addFlashAttribute("corporateSent", true);

            return redirectUrl;
        }

        if (result.hasErrors()) {

            redirectAttributes.addFlashAttribute(
                    BINDING_RESULT_KEY, result
            );

            redirectAttributes.addFlashAttribute(
                    FORM_NAME, form
            );

            return redirectUrl;
        }

        if (captchaService.rejects(request)) {

            redirectAttributes.addFlashAttribute("captchaError", true);

            redirectAttributes.addFlashAttribute(
                    FORM_NAME, form
            );

            return redirectUrl;
        }

        try {

            rateLimitService.acquireAll(
                    new RateLimitService.Rule(
                            "corporate-request:ip:" + request.getRemoteAddr(),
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

            request.setAttribute(
                    "rateLimitMinutes",
                    ex.getRemainingMinutes()
            );

            request.setAttribute(
                    "rateLimitedCorporateForm",
                    form
            );

            return from.equals("corporate")
                    ? "forward:/corporate"
                    : "forward:/";
        }

        corporateRequestService.createRequest(form);

        redirectAttributes.addFlashAttribute(
                "corporateSent", true
        );

        return redirectUrl;
    }
}
package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.service.CorporateRequestService;

@Controller
@RequiredArgsConstructor
public class CorporateRequestController {

    private static final String FORM_NAME = "corporateRequestForm";
    private static final String BINDING_RESULT_KEY = BindingResult.MODEL_KEY_PREFIX + FORM_NAME;

    private final CorporateRequestService corporateRequestService;

    @PostMapping("/corporate-request")
    public String createRequest(@Valid @ModelAttribute(FORM_NAME) CorporateRequestForm form,
                                BindingResult result,
                                @RequestParam(defaultValue = "") String from,
                                RedirectAttributes redirectAttributes) {

        String redirectUrl = "redirect:/#corporate";
        if (from.equals("corporate")) {
            redirectUrl = "redirect:/corporate#request";
        }

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute(BINDING_RESULT_KEY, result);
            redirectAttributes.addFlashAttribute(FORM_NAME, form);
            return redirectUrl;
        }

        corporateRequestService.createRequest(form);
        redirectAttributes.addFlashAttribute("corporateSent", true);

        return redirectUrl;
    }
}

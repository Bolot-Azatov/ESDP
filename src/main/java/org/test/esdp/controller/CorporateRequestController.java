package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CorporateRequestForm;
import org.test.esdp.service.CorporateRequestService;

@Controller
@RequiredArgsConstructor
public class CorporateRequestController {

    private final CorporateRequestService corporateRequestService;

    @PostMapping("/corporate-request")
    public String createRequest(@Valid @ModelAttribute("corporateRequestForm") CorporateRequestForm form,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("corporateCourses", corporateRequestService.getCourses());
            return "index";
        }

        corporateRequestService.createRequest(form);
        redirectAttributes.addFlashAttribute("corporateSent", true);

        return "redirect:/#corporate";
    }
}
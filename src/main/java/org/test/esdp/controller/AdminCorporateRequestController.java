package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.service.CorporateRequestService;

@Controller
@RequiredArgsConstructor
public class AdminCorporateRequestController {

    private static final int PAGE_SIZE = 20;

    private final CorporateRequestService corporateRequestService;

    @GetMapping("/admin/corporate-requests")
    public String requests(@RequestParam(required = false) CorporateRequest.Status status,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {

        Page<CorporateRequest> requestsPage = corporateRequestService.getRequests(status, page, PAGE_SIZE);

        model.addAttribute("page", requestsPage);
        model.addAttribute("requests", requestsPage.getContent());
        model.addAttribute("statuses", CorporateRequest.Status.values());
        model.addAttribute("selectedStatus", status);

        return "admin/corporate-requests";
    }

    @PostMapping("/admin/corporate-requests/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam CorporateRequest.Status newStatus,
                               @RequestParam(required = false) CorporateRequest.Status status,
                               @RequestParam(defaultValue = "0") int page,
                               RedirectAttributes redirectAttributes) {

        try {
            corporateRequestService.updateStatus(id, newStatus);
            redirectAttributes.addFlashAttribute("corporateSuccess", "admin.corporate.statusUpdated");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("corporateError", "admin.corporate.statusError");
        }
        redirectAttributes.addFlashAttribute("requestNumber", String.valueOf(id));

        String url = "redirect:/admin/corporate-requests?page=" + page;
        if (status != null) {
            url = url + "&status=" + status.name();
        }
        return url;
    }
}
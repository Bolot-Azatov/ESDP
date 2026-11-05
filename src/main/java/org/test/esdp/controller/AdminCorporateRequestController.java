package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
}
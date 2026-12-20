package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.service.RefundRequestService;
import org.test.esdp.service.UserService;

/** Заявки учеников на возврат в админке: список, просмотр, одобрение и отклонение (SCRUM-658). */
@Controller
@RequiredArgsConstructor
public class AdminRefundRequestController {

    private static final int PAGE_SIZE = 20;

    private final RefundRequestService refundRequestService;
    private final UserService userService;

    @GetMapping("/admin/refund-requests")
    public String requests(@RequestParam(required = false) RefundRequest.Status status,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<RefundRequest> requests = refundRequestService.getPage(status, page, PAGE_SIZE);
        model.addAttribute("page", requests);
        model.addAttribute("requests", requests.getContent());
        model.addAttribute("statuses", RefundRequest.Status.values());
        model.addAttribute("selectedStatus", status);
        return "admin/refund-requests";
    }

    @GetMapping("/admin/refund-requests/{id}")
    public String request(@PathVariable Long id, Model model) {
        RefundRequest refund = refundRequestService.get(id);
        model.addAttribute("refund", refund);
        model.addAttribute("grace", refundRequestService.checkGrace(refund.getOrder()));
        model.addAttribute("history", refundRequestService.getHistory(refund.getOrder()));
        return "admin/refund-request";
    }

    @PostMapping("/admin/refund-requests/{id}/approve")
    public String approve(@PathVariable Long id,
                          @RequestParam(required = false) String comment,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        User admin = userService.getByEmail(authentication.getName());
        try {
            refundRequestService.approve(id, admin, comment);
            redirectAttributes.addFlashAttribute("refundReviewed", "admin.refund.approved");
        } catch (RefundRequestException e) {
            redirectAttributes.addFlashAttribute("refundReviewError", e.getMessageKey());
            redirectAttributes.addFlashAttribute("refundComment", comment);
        }
        return "redirect:/admin/refund-requests/" + id;
    }

    @PostMapping("/admin/refund-requests/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String comment,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        User admin = userService.getByEmail(authentication.getName());
        try {
            refundRequestService.reject(id, admin, comment);
            redirectAttributes.addFlashAttribute("refundReviewed", "admin.refund.rejected");
        } catch (RefundRequestException e) {
            redirectAttributes.addFlashAttribute("refundReviewError", e.getMessageKey());
            redirectAttributes.addFlashAttribute("refundComment", comment);
        }
        return "redirect:/admin/refund-requests/" + id;
    }
}

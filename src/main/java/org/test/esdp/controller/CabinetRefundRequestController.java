package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.Order;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.service.RefundRequestService;
import org.test.esdp.service.UserService;

import java.util.List;

/** Заявка ученика на возврат денег за оплаченный заказ (SCRUM-658). */
@Controller
@RequiredArgsConstructor
public class CabinetRefundRequestController {

    private final RefundRequestService refundRequestService;
    private final UserService userService;

    @GetMapping("/cabinet/orders/{orderId}/refund")
    public String refundPage(@PathVariable Long orderId, Authentication authentication, Model model) {
        User user = userService.getByEmail(authentication.getName());
        Order order = refundRequestService.getOwnOrder(user, orderId);
        List<RefundRequest> history = refundRequestService.getHistory(order);

        model.addAttribute("order", order);
        model.addAttribute("requests", history);
        model.addAttribute("canRequest", refundRequestService.canRequest(order, history));
        return "cabinet/refund-request";
    }

    @PostMapping("/cabinet/orders/{orderId}/refund")
    public String createRequest(@PathVariable Long orderId,
                                @RequestParam(required = false) String reason,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        try {
            refundRequestService.create(user, orderId, reason);
            redirectAttributes.addFlashAttribute("refundSent", true);
        } catch (RefundRequestException e) {
            redirectAttributes.addFlashAttribute("refundError", e.getMessageKey());
            redirectAttributes.addFlashAttribute("refundReason", reason);
        }
        return "redirect:/cabinet/orders/" + orderId + "/refund";
    }
}

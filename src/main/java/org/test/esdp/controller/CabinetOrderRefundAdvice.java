package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.service.RefundRequestService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.Map;

/**
 * Для «Моих покупок» — последняя заявка на возврат по каждому заказу ученика (SCRUM-658):
 * у оплаченного заказа шаблон orders.ftlh показывает её статус или ссылку «Запросить возврат».
 * Ключ — id заказа строкой. Сервисы берутся через ObjectProvider, чтобы срезы @WebMvcTest их не требовали.
 */
@ControllerAdvice(assignableTypes = CabinetOrderController.class)
@RequiredArgsConstructor
public class CabinetOrderRefundAdvice {

    private final ObjectProvider<RefundRequestService> refundRequestService;
    private final ObjectProvider<UserService> userService;

    @ModelAttribute("refundRequests")
    public Map<String, RefundRequest> refundRequests(Authentication authentication) {
        RefundRequestService refunds = refundRequestService.getIfAvailable();
        UserService users = userService.getIfAvailable();
        if (refunds == null || users == null
                || authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return Map.of();
        }
        User user = users.getByEmail(authentication.getName());
        if (user == null) {
            return Map.of();
        }

        Map<String, RefundRequest> byOrder = new HashMap<>();
        refunds.getLatestByOrder(user).forEach((orderId, request) -> byOrder.put(String.valueOf(orderId), request));
        return byOrder;
    }
}

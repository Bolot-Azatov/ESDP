package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.Order;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.OrderService;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Controller
@RequestMapping("/payments/freedompay")
@RequiredArgsConstructor
@Slf4j
public class FreedomPayController {

    private final FreedomPayService freedomPayService;
    private final OrderService orderService;
    private final OrderEventService orderEventService;

    @PostMapping(value = "/result", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> result(HttpServletRequest request) {
        Map<String, String> params = extractParams(request);

        if (!freedomPayService.isValidCallbackSignature("result", params)) {
            log.warn("FreedomPay callback отклонен: неверная подпись pg_sig");
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(freedomPayService.buildCallbackResponseXml("error", "Invalid signature"));
        }

        Long orderId = resolveOrderId(params);
        if (orderId == null) {
            log.warn("FreedomPay callback: не удалось определить orderId из pg_order_id={}", params.get("pg_order_id"));
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(freedomPayService.buildCallbackResponseXml("error", "Order ID not found"));
        }

        String pgResult = params.get("pg_result");
        String pgPaymentId = params.get("pg_payment_id");

        if (!"1".equals(pgResult)) {
            String reason = params.getOrDefault("pg_failure_description", "Платёж не прошёл");
            log.info("FreedomPay: неуспешная оплата заказа #{} (paymentId={}): {}", orderId, pgPaymentId, reason);
            orderEventService.recordFailure(orderId, "FreedomPay pg_result=" + pgResult + ": " + reason);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(freedomPayService.buildCallbackResponseXml("ok", "Failure acknowledged"));
        }

        Order order = orderService.getOrder(orderId);
        if (!matchesAmountAndCurrency(order, params)) {
            log.error("FreedomPay: несовпадение суммы/валюты для заказа #{}! Ожидалось {} {}, пришло {} {}",
                    orderId, order.getAmount(), order.getCurrency(),
                    params.get("pg_amount"), params.get("pg_currency"));
            orderEventService.recordFailure(orderId, "Несовпадение суммы или валюты в callback FreedomPay");
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(freedomPayService.buildCallbackResponseXml("rejected", "Amount mismatch"));
        }

        if (pgPaymentId != null && !pgPaymentId.isBlank()) {
            orderService.attachPaymentId(orderId, pgPaymentId);
        }

        boolean marked = orderService.markPaid(orderId);
        log.info("FreedomPay: заказ #{} обработан (markPaid={})", orderId, marked);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_XML)
                .body(freedomPayService.buildCallbackResponseXml("ok", "Payment confirmed"));
    }

    @GetMapping("/success")
    public String success(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("paymentSuccess", "Оплата успешно выполнена! Доступ открыт.");
        return "redirect:/cabinet/orders";
    }

    @GetMapping("/failure")
    public String failure(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("paymentError", "Оплата была отменена или не завершена. Вы можете попробовать снова.");
        return "redirect:/cabinet/orders";
    }

    private Map<String, String> extractParams(HttpServletRequest request) {
        Map<String, String> result = new TreeMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                result.put(key, values[0]);
            }
        });
        return result;
    }

    private Long resolveOrderId(Map<String, String> params) {
        String raw = params.get("app_order_id");
        if (raw == null || raw.isBlank()) {
            String pgOrderId = params.get("pg_order_id");
            if (pgOrderId != null && !pgOrderId.isBlank()) {
                int dash = pgOrderId.indexOf('-');
                raw = dash > 0 ? pgOrderId.substring(0, dash) : pgOrderId;
            }
        }
        if (raw == null || !raw.matches("\\d{1,18}")) {
            return null;
        }
        return Long.parseLong(raw);
    }

    private boolean matchesAmountAndCurrency(Order order, Map<String, String> params) {
        String amountStr = params.get("pg_amount");
        String currency = params.get("pg_currency");
        if (amountStr == null || currency == null) {
            return false;
        }
        try {
            BigDecimal paidAmount = new BigDecimal(amountStr.trim());
            return order.getAmount().compareTo(paidAmount) == 0
                    && order.getCurrency().equalsIgnoreCase(currency.trim());
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
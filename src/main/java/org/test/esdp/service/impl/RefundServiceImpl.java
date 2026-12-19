package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.RefundService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefundServiceImpl implements RefundService {

    private static final int MAX_REASON_LENGTH = 300;
    private static final int MAX_COMMENT_LENGTH = 500;

    private final OrderRepository orderRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final OrderEventService orderEventService;
    private final FreedomPayService freedomPayService;
    private final EmailService emailService;
    private final MessageSource messageSource;
    private final Clock clock;

    @Override
    @Transactional
    public Result refund(Long orderId, BigDecimal amount, String reason) {
        Order order = findOrder(orderId);

        if (order.getStatus() != Order.OrderStatus.PAID) {
            log.warn("Возврат по заказу {} отклонён: статус {}", orderId, order.getStatus());
            orderEventService.recordFailure(orderId, "возврат отклонён, статус " + order.getStatus());
            return Result.NOT_PAID;
        }

        BigDecimal refundAmount = amount;
        if (refundAmount == null) {
            refundAmount = order.getAmount();
        }
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0 || refundAmount.compareTo(order.getAmount()) > 0) {
            log.warn("Возврат по заказу {} отклонён: сумма {} при оплате {}", orderId, refundAmount, order.getAmount());
            return Result.WRONG_AMOUNT;
        }
        refundAmount = refundAmount.setScale(2, RoundingMode.HALF_UP);

        String cleanReason = cleanReason(reason);
        boolean throughFreedomPay = freedomPayService.isEnabled()
                && order.getPaymentId() != null && !order.getPaymentId().isBlank();

        if (throughFreedomPay) {
            try {
                freedomPayService.refund(order, refundAmount);
            } catch (RuntimeException e) {
                log.error("Возврат по заказу {} через FreedomPay не прошёл: {}", orderId, e.getMessage());
                orderEventService.recordFailure(orderId, "возврат через FreedomPay не прошёл: " + e.getMessage());
                return Result.PAYMENT_ERROR;
            }
        }

        LocalDateTime now = LocalDateTime.now(clock);
        int updated = orderRepository.changeStatus(orderId, Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, now);
        if (updated == 0) {
            log.warn("Заказ {} не переведён в возврат: статус уже изменился", orderId);
            orderEventService.recordFailure(orderId, "возврат отклонён, статус уже изменился");
            return Result.NOT_PAID;
        }

        Order refunded = findOrder(orderId);
        refunded.setRefundAmount(refundAmount);
        refunded.setRefundReason(cleanReason);
        refunded.setRefundedAt(now);
        orderRepository.save(refunded);

        orderEventService.record(refunded, OrderEvent.Action.REFUNDED,
                Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED,
                buildComment(refundAmount, refunded.getCurrency(), throughFreedomPay, cleanReason));

        if (refunded.getCourse() != null) {
            blockAccess(refunded);
        }

        log.info("Оформлен возврат {} {} по заказу {}", refundAmount, refunded.getCurrency(), orderId);
        sendLetter(refunded, refundAmount);
        return Result.DONE;
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));
    }

    private String cleanReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return null;
        }
        String trimmed = reason.trim();
        if (trimmed.length() > MAX_REASON_LENGTH) {
            trimmed = trimmed.substring(0, MAX_REASON_LENGTH);
        }
        return trimmed;
    }

    private String buildComment(BigDecimal amount, String currency, boolean throughFreedomPay, String reason) {
        String comment = "Возврат " + amount + " " + currency;
        if (throughFreedomPay) {
            comment = comment + " через FreedomPay";
        } else {
            comment = comment + " вручную";
        }
        if (reason != null) {
            comment = comment + ". Причина: " + reason;
        }
        if (comment.length() > MAX_COMMENT_LENGTH) {
            comment = comment.substring(0, MAX_COMMENT_LENGTH);
        }
        return comment;
    }

    private void blockAccess(Order order) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByUserIdAndCourseId(
                order.getUser().getId(), order.getCourse().getId());
        if (enrollment.isEmpty()) {
            return;
        }
        Enrollment found = enrollment.get();
        found.setStatus(Enrollment.Status.BLOCKED);
        enrollmentRepository.save(found);
        log.info("Доступ к курсу {} пользователя id={} закрыт после возврата",
                order.getCourse().getId(), order.getUser().getId());
    }

    private void sendLetter(Order order, BigDecimal amount) {
        User user = order.getUser();
        Locale locale = ContentLanguage.localeOf(user.getLanguage());
        String title;
        if (order.getCourse() != null) {
            title = order.getCourse().getTitle();
        } else {
            title = order.getProduct().getTitle();
        }
        String subject = messageSource.getMessage("mail.refund.subject", null, locale);
        String text = messageSource.getMessage("mail.refund.text",
                new Object[]{user.getFirstName(), title, amount.toPlainString() + " " + order.getCurrency()}, locale);

        try {
            emailService.send(user.getEmail(), subject, text);
        } catch (MailException e) {
            log.error("Не удалось отправить письмо о возврате пользователю id={} (тип ошибки: {})",
                    user.getId(), e.getClass().getSimpleName());
        }
    }
}

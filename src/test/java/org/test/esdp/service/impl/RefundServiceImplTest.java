package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.test.esdp.model.Course;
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
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private OrderEventService orderEventService;

    @Mock
    private FreedomPayService freedomPayService;

    @Mock
    private EmailService emailService;

    @Mock
    private MessageSource messageSource;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-19T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private RefundServiceImpl refundService;

    @BeforeEach
    void mailTexts() {
        lenient().when(messageSource.getMessage(anyString(), any(), any())).thenReturn("text");
    }

    @Test
    void fullRefundThroughFreedomPayClosesAccess() {
        Order order = paidOrder();
        Enrollment enrollment = Enrollment.builder().status(Enrollment.Status.ACTIVE).build();
        LocalDateTime now = LocalDateTime.now(clock);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(freedomPayService.isEnabled()).thenReturn(true);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, now)).thenReturn(1);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        RefundService.Result result = refundService.refund(10L, null, "Передумал");

        assertEquals(RefundService.Result.DONE, result);
        verify(freedomPayService).refund(order, new BigDecimal("1500.00"));
        assertEquals(new BigDecimal("1500.00"), order.getRefundAmount());
        assertEquals("Передумал", order.getRefundReason());
        assertEquals(now, order.getRefundedAt());
        assertEquals(Enrollment.Status.BLOCKED, enrollment.getStatus());
        verify(enrollmentRepository).save(enrollment);
        verify(emailService).send(eq("student@test.local"), anyString(), anyString());

        ArgumentCaptor<String> comment = ArgumentCaptor.forClass(String.class);
        verify(orderEventService).record(eq(order), eq(OrderEvent.Action.REFUNDED),
                eq(Order.OrderStatus.PAID), eq(Order.OrderStatus.REFUNDED), comment.capture());
        assertEquals("Возврат 1500.00 KGS через FreedomPay. Причина: Передумал", comment.getValue());
    }

    @Test
    void partialRefundUsesGivenAmount() {
        Order order = paidOrder();
        LocalDateTime now = LocalDateTime.now(clock);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(freedomPayService.isEnabled()).thenReturn(true);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, now)).thenReturn(1);

        RefundService.Result result = refundService.refund(10L, new BigDecimal("500.00"), "Часть курса пройдена");

        assertEquals(RefundService.Result.DONE, result);
        verify(freedomPayService).refund(order, new BigDecimal("500.00"));
        assertEquals(new BigDecimal("500.00"), order.getRefundAmount());
    }

    @Test
    void manualRefundWhenFreedomPayIsOff() {
        Order order = paidOrder();
        LocalDateTime now = LocalDateTime.now(clock);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(freedomPayService.isEnabled()).thenReturn(false);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, now)).thenReturn(1);

        RefundService.Result result = refundService.refund(10L, null, null);

        assertEquals(RefundService.Result.DONE, result);
        verify(freedomPayService, never()).refund(any(), any());
        assertNull(order.getRefundReason());
        verify(orderEventService).record(order, OrderEvent.Action.REFUNDED,
                Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, "Возврат 1500.00 KGS вручную");
    }

    @Test
    void notPaidOrderCannotBeRefunded() {
        Order order = paidOrder();
        order.setStatus(Order.OrderStatus.PENDING);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        RefundService.Result result = refundService.refund(10L, null, "Причина");

        assertEquals(RefundService.Result.NOT_PAID, result);
        verify(freedomPayService, never()).refund(any(), any());
        verify(orderRepository, never()).changeStatus(any(), any(), any(), any());
    }

    @Test
    void refundedOrderCannotBeRefundedAgain() {
        Order order = paidOrder();
        order.setStatus(Order.OrderStatus.REFUNDED);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        RefundService.Result result = refundService.refund(10L, null, "Ещё раз");

        assertEquals(RefundService.Result.NOT_PAID, result);
        verify(freedomPayService, never()).refund(any(), any());
    }

    @Test
    void amountAbovePaidIsRejected() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(paidOrder()));

        RefundService.Result result = refundService.refund(10L, new BigDecimal("2000.00"), "Причина");

        assertEquals(RefundService.Result.WRONG_AMOUNT, result);
        verify(freedomPayService, never()).refund(any(), any());
    }

    @Test
    void zeroAmountIsRejected() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(paidOrder()));

        RefundService.Result result = refundService.refund(10L, BigDecimal.ZERO, "Причина");

        assertEquals(RefundService.Result.WRONG_AMOUNT, result);
    }

    @Test
    void freedomPayErrorKeepsOrderPaid() {
        Order order = paidOrder();
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(freedomPayService.isEnabled()).thenReturn(true);
        doThrow(new IllegalStateException("FreedomPay error [900811]: declined"))
                .when(freedomPayService).refund(any(), any());

        RefundService.Result result = refundService.refund(10L, null, "Причина");

        assertEquals(RefundService.Result.PAYMENT_ERROR, result);
        assertEquals(Order.OrderStatus.PAID, order.getStatus());
        verify(orderRepository, never()).changeStatus(any(), any(), any(), any());
        verify(orderEventService).recordFailure(eq(10L), anyString());
        verify(emailService, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void statusChangedByAnotherRequestIsNotRefundedTwice() {
        Order order = paidOrder();
        LocalDateTime now = LocalDateTime.now(clock);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(freedomPayService.isEnabled()).thenReturn(false);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PAID, Order.OrderStatus.REFUNDED, now)).thenReturn(0);

        RefundService.Result result = refundService.refund(10L, null, "Причина");

        assertEquals(RefundService.Result.NOT_PAID, result);
        verify(orderEventService, never()).record(any(), eq(OrderEvent.Action.REFUNDED), any(), any(), any());
    }

    private Order paidOrder() {
        User user = User.builder().email("student@test.local").firstName("Айжан").language("ru").build();
        user.setId(1L);
        Course course = Course.builder().title("Экология мозга").build();
        course.setId(5L);
        Order order = Order.builder()
                .user(user)
                .course(course)
                .amount(new BigDecimal("1500.00"))
                .currency("KGS")
                .status(Order.OrderStatus.PAID)
                .paymentId("123456")
                .build();
        order.setId(10L);
        return order;
    }
}

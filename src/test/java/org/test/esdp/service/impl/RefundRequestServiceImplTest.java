package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.RefundGraceView;
import org.test.esdp.exception.RefundRequestException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.Product;
import org.test.esdp.model.RefundRequest;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.RefundRequestRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundRequestServiceImplTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 19, 12, 0);

    @Mock
    private RefundRequestRepository refundRequestRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseService courseService;
    @Mock
    private ProgressService progressService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-19T06:00:00Z"), ZoneId.of("Asia/Bishkek"));

    private RefundRequestServiceImpl service() {
        return new RefundRequestServiceImpl(refundRequestRepository, orderRepository, enrollmentRepository,
                courseService, progressService, clock);
    }

    @Test
    void studentCreatesRequestForOwnPaidOrder() {
        User student = user(1L);
        Order order = order(10L, student, Order.OrderStatus.PAID);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(refundRequestRepository.saveAndFlush(any(RefundRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        RefundRequest request = service().create(student, 10L, "  Курс не подошёл  ");

        assertEquals(RefundRequest.Status.NEW, request.getStatus());
        assertEquals("Курс не подошёл", request.getReason());
        assertEquals(order, request.getOrder());
        assertEquals(student, request.getUser());
    }

    @Test
    void secondRequestIsForbiddenWhileFirstIsActive() {
        User student = user(1L);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(10L, student, Order.OrderStatus.PAID)));
        when(refundRequestRepository.existsByOrderIdAndStatusIn(eq(10L), anyCollection())).thenReturn(true);

        RefundRequestException e = assertThrows(RefundRequestException.class,
                () -> service().create(student, 10L, "Ещё раз"));

        assertEquals("cabinet.refund.error.active", e.getMessageKey());
        verify(refundRequestRepository, never()).saveAndFlush(any());
    }

    @Test
    void doubleClickHittingUniqueIndexIsReportedAsActiveRequest() {
        User student = user(1L);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(10L, student, Order.OrderStatus.PAID)));
        when(refundRequestRepository.saveAndFlush(any(RefundRequest.class)))
                .thenThrow(new DataIntegrityViolationException("uq_refund_requests_active_order"));

        RefundRequestException e = assertThrows(RefundRequestException.class,
                () -> service().create(student, 10L, "Причина"));

        assertEquals("cabinet.refund.error.active", e.getMessageKey());
    }

    @Test
    void foreignOrderIsNotFound() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(10L, user(2L), Order.OrderStatus.PAID)));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service().create(user(1L), 10L, "Причина"));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        verify(refundRequestRepository, never()).saveAndFlush(any());
    }

    @Test
    void notPaidOrderCannotBeRefunded() {
        User student = user(1L);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(10L, student, Order.OrderStatus.PENDING)));

        RefundRequestException e = assertThrows(RefundRequestException.class,
                () -> service().create(student, 10L, "Причина"));

        assertEquals("cabinet.refund.error.notPaid", e.getMessageKey());
    }

    @Test
    void reasonIsRequiredAndLimited() {
        User student = user(1L);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(10L, student, Order.OrderStatus.PAID)));

        assertEquals("cabinet.refund.error.reasonRequired",
                assertThrows(RefundRequestException.class, () -> service().create(student, 10L, "   ")).getMessageKey());
        assertEquals("cabinet.refund.error.reasonTooLong",
                assertThrows(RefundRequestException.class, () -> service().create(student, 10L, "я".repeat(2001))).getMessageKey());
    }

    @Test
    void canRequestOnlyPaidOrderWithoutActiveRequest() {
        Order paid = order(10L, user(1L), Order.OrderStatus.PAID);

        assertTrue(service().canRequest(paid, List.of()));
        assertTrue(service().canRequest(paid, List.of(request(1L, paid, RefundRequest.Status.REJECTED))));
        assertFalse(service().canRequest(paid, List.of(request(1L, paid, RefundRequest.Status.NEW))));
        assertFalse(service().canRequest(paid, List.of(request(1L, paid, RefundRequest.Status.APPROVED))));
        assertFalse(service().canRequest(order(11L, user(1L), Order.OrderStatus.REFUNDED), List.of()));
    }

    @Test
    void latestRequestIsTakenForEachOrder() {
        User student = user(1L);
        Order first = order(10L, student, Order.OrderStatus.PAID);
        Order second = order(11L, student, Order.OrderStatus.PAID);
        RefundRequest newest = request(3L, first, RefundRequest.Status.NEW);
        RefundRequest older = request(2L, first, RefundRequest.Status.REJECTED);
        RefundRequest other = request(1L, second, RefundRequest.Status.APPROVED);
        when(refundRequestRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(newest, older, other));

        Map<Long, RefundRequest> latest = service().getLatestByOrder(student);

        assertEquals(2, latest.size());
        assertEquals(newest, latest.get(10L));
        assertEquals(other, latest.get(11L));
    }

    @Test
    void adminApprovesNewRequest() {
        User admin = user(99L);
        RefundRequest request = request(5L, order(10L, user(1L), Order.OrderStatus.PAID), RefundRequest.Status.NEW);
        when(refundRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        service().approve(5L, admin, "  Вернём полную сумму  ");

        ArgumentCaptor<RefundRequest> saved = ArgumentCaptor.forClass(RefundRequest.class);
        verify(refundRequestRepository).save(saved.capture());
        assertEquals(RefundRequest.Status.APPROVED, saved.getValue().getStatus());
        assertEquals("Вернём полную сумму", saved.getValue().getAdminComment());
        assertEquals(admin, saved.getValue().getReviewedBy());
        assertEquals(NOW, saved.getValue().getReviewedAt());
    }

    @Test
    void approveWithoutCommentIsAllowed() {
        RefundRequest request = request(5L, order(10L, user(1L), Order.OrderStatus.PAID), RefundRequest.Status.NEW);
        when(refundRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        service().approve(5L, user(99L), "  ");

        assertEquals(RefundRequest.Status.APPROVED, request.getStatus());
        assertNull(request.getAdminComment());
    }

    @Test
    void adminRejectsWithComment() {
        RefundRequest request = request(5L, order(10L, user(1L), Order.OrderStatus.PAID), RefundRequest.Status.NEW);
        when(refundRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        service().reject(5L, user(99L), "Курс пройден больше чем на половину");

        assertEquals(RefundRequest.Status.REJECTED, request.getStatus());
        assertEquals("Курс пройден больше чем на половину", request.getAdminComment());
        verify(refundRequestRepository).save(request);
    }

    @Test
    void rejectWithoutCommentIsForbidden() {
        RefundRequestException e = assertThrows(RefundRequestException.class,
                () -> service().reject(5L, user(99L), " "));

        assertEquals("admin.refund.error.commentRequired", e.getMessageKey());
        verify(refundRequestRepository, never()).save(any());
    }

    @Test
    void reviewedRequestCannotBeReviewedAgain() {
        RefundRequest request = request(5L, order(10L, user(1L), Order.OrderStatus.PAID), RefundRequest.Status.REJECTED);
        when(refundRequestRepository.findById(5L)).thenReturn(Optional.of(request));

        RefundRequestException e = assertThrows(RefundRequestException.class,
                () -> service().approve(5L, user(99L), "Передумали"));

        assertEquals("admin.refund.error.notNew", e.getMessageKey());
        assertEquals(RefundRequest.Status.REJECTED, request.getStatus());
    }

    @Test
    void requestWithinSevenDaysAndTenPercentFitsGraceTerms() {
        Order order = courseOrder(NOW.minusDays(3));
        progress(order, 10);

        RefundGraceView grace = service().checkGrace(order);

        assertEquals(3, grace.getDaysSincePayment());
        assertEquals(10, grace.getProgressPercent());
        assertTrue(grace.isWithinGrace());
    }

    @Test
    void exactlySevenDaysAfterPaymentStillFits() {
        Order order = courseOrder(NOW.minusDays(7));
        progress(order, 0);

        assertTrue(service().checkGrace(order).isWithinGrace());
    }

    @Test
    void moreThanSevenDaysDoesNotFit() {
        Order order = courseOrder(NOW.minusDays(7).minusMinutes(1));
        progress(order, 0);

        RefundGraceView grace = service().checkGrace(order);

        assertFalse(grace.isDaysOk());
        assertTrue(grace.isProgressOk());
        assertFalse(grace.isWithinGrace());
    }

    @Test
    void moreThanTenPercentOfCourseDoesNotFit() {
        Order order = courseOrder(NOW.minusDays(1));
        progress(order, 11);

        RefundGraceView grace = service().checkGrace(order);

        assertTrue(grace.isDaysOk());
        assertFalse(grace.isProgressOk());
        assertFalse(grace.isWithinGrace());
    }

    @Test
    void productOrderIsCheckedByDaysOnly() {
        Order order = order(10L, user(1L), Order.OrderStatus.PAID);
        order.setProduct(new Product());
        order.setPaidAt(NOW.minusDays(2));

        RefundGraceView grace = service().checkGrace(order);

        assertNull(grace.getProgressPercent());
        assertTrue(grace.isWithinGrace());
        verify(enrollmentRepository, never()).findByUserIdAndCourseId(any(), any());
    }

    private Order courseOrder(LocalDateTime paidAt) {
        Order order = order(10L, user(1L), Order.OrderStatus.PAID);
        Course course = Course.builder().title("Курс").build();
        course.setId(20L);
        order.setCourse(course);
        order.setPaidAt(paidAt);
        return order;
    }

    private void progress(Order order, int percent) {
        Enrollment enrollment = new Enrollment();
        CourseStructure structure = new CourseStructure(order.getCourse(), List.of());
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 20L)).thenReturn(Optional.of(enrollment));
        when(courseService.getStructure(20L)).thenReturn(structure);
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(percent);
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        return user;
    }

    private Order order(Long id, User user, Order.OrderStatus status) {
        Order order = Order.builder()
                .user(user)
                .amount(new BigDecimal("1500.00"))
                .currency("KGS")
                .status(status)
                .build();
        order.setId(id);
        return order;
    }

    private RefundRequest request(Long id, Order order, RefundRequest.Status status) {
        RefundRequest request = RefundRequest.builder()
                .order(order)
                .user(order.getUser())
                .reason("Причина")
                .status(status)
                .build();
        request.setId(id);
        return request;
    }
}

package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.OrderEventService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private OrderEventService orderEventService;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void secondMarkPaidDoesNotExtendAccessAgain() {
        Order order = order(Order.OrderStatus.PAID);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID))
                .thenReturn(1)
                .thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        boolean first = orderService.markPaid(10L);
        boolean second = orderService.markPaid(10L);

        assertTrue(first);
        assertFalse(second);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
        verify(orderEventService, times(1)).recordFailure(eq(10L), anyString());
    }

    @Test
    void alreadyProcessedOrderIsNotPaid() {
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        boolean result = orderService.markPaid(10L);

        assertFalse(result);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void secondCancelIsRejected() {
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED))
                .thenReturn(1)
                .thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        assertTrue(orderService.cancel(10L));
        assertFalse(orderService.cancel(10L));
    }

    @Test
    void createWithUnpublishedCourseIsNotFound() {
        User user = user();
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.create(user, 5L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createReturnsExistingPendingOrder() {
        User user = user();
        Course course = course(30);
        Order pending = order(Order.OrderStatus.PENDING);
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.of(pending));

        Order result = orderService.create(user, 5L);

        assertEquals(pending, result);
        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderEventService);
    }

    @Test
    void createSavesNewPendingOrderWithCoursePrice() {
        User user = user();
        Course course = course(30);
        course.setPrice(new BigDecimal("1500.00"));
        course.setCurrency("KGS");
        Order saved = order(Order.OrderStatus.PENDING);
        saved.setAmount(new BigDecimal("1500.00"));
        saved.setCurrency("KGS");
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenReturn(saved);

        Order result = orderService.create(user, 5L);

        assertEquals(saved, result);
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order created = captor.getValue();
        assertEquals(user, created.getUser());
        assertEquals(course, created.getCourse());
        assertEquals(new BigDecimal("1500.00"), created.getAmount());
        assertEquals("KGS", created.getCurrency());
        assertEquals(Order.OrderStatus.PENDING, created.getStatus());
        verify(orderEventService).record(saved, OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING,
                "Курс «Курс», сумма 1500.00 KGS");
    }

    @Test
    void firstPurchaseCreatesEnrollmentForCourseDuration() {
        Order order = order(Order.OrderStatus.PENDING);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());
        LocalDateTime before = LocalDateTime.now();

        boolean result = orderService.markPaid(10L);

        LocalDateTime after = LocalDateTime.now();
        assertTrue(result);
        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertEquals(Enrollment.Status.ACTIVE, saved.getStatus());
        assertEquals(Enrollment.SourceType.PURCHASE, saved.getSourceType());
        assertFalse(saved.getAccessEndDate().isBefore(before.plusDays(30)));
        assertFalse(saved.getAccessEndDate().isAfter(after.plusDays(30)));
    }

    @Test
    void firstPurchaseWithoutDurationGivesNinetyDays() {
        Order order = order(Order.OrderStatus.PENDING);
        order.getCourse().setAccessDurationDays(null);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());
        LocalDateTime before = LocalDateTime.now();

        orderService.markPaid(10L);

        LocalDateTime after = LocalDateTime.now();
        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertFalse(saved.getAccessEndDate().isBefore(before.plusDays(90)));
        assertFalse(saved.getAccessEndDate().isAfter(after.plusDays(90)));
    }

    @Test
    void repeatPurchaseExtendsActiveAccessFromEndDate() {
        Order order = order(Order.OrderStatus.PENDING);
        LocalDateTime oldEnd = LocalDateTime.now().plusDays(10);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, oldEnd);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(oldEnd.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void repeatPurchaseExtendsExpiredAccessFromToday() {
        Order order = order(Order.OrderStatus.PENDING);
        Enrollment existing = enrollment(Enrollment.Status.EXPIRED, LocalDateTime.now().minusDays(5));
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));
        LocalDateTime before = LocalDateTime.now();

        orderService.markPaid(10L);

        LocalDateTime after = LocalDateTime.now();
        assertFalse(existing.getAccessEndDate().isBefore(before.plusDays(30)));
        assertFalse(existing.getAccessEndDate().isAfter(after.plusDays(30)));
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
    }

    @Test
    void paymentUnblocksBlockedEnrollment() {
        Order order = order(Order.OrderStatus.PENDING);
        Enrollment existing = enrollment(Enrollment.Status.BLOCKED, LocalDateTime.now().plusDays(10));
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
    }

    @Test
    void cancelPendingOrderDoesNotGrantAccess() {
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        boolean result = orderService.cancel(10L);

        assertTrue(result);
        verifyNoInteractions(enrollmentRepository);
        verify(orderEventService).record(order, OrderEvent.Action.CANCELLED,
                Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, null);
    }

    private static User user() {
        User user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        return user;
    }

    private static Course course(Integer days) {
        Course course = new Course();
        course.setId(5L);
        course.setTitle("Курс");
        course.setAccessDurationDays(days);
        return course;
    }

    private static Order order(Order.OrderStatus status) {
        Order order = new Order();
        order.setId(10L);
        order.setUser(user());
        order.setCourse(course(30));
        order.setStatus(status);
        return order;
    }

    private static Enrollment enrollment(Enrollment.Status status, LocalDateTime endDate) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(status);
        enrollment.setSourceType(Enrollment.SourceType.PURCHASE);
        enrollment.setAccessStartDate(LocalDateTime.now().minusDays(30));
        enrollment.setAccessEndDate(endDate);
        return enrollment;
    }
}
package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.OrderEventService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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

    private static Order order(Order.OrderStatus status) {
        User user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");

        Course course = new Course();
        course.setId(5L);
        course.setTitle("Курс");
        course.setAccessDurationDays(30);

        Order order = new Order();
        order.setId(10L);
        order.setUser(user);
        order.setCourse(course);
        order.setStatus(status);
        return order;
    }
}
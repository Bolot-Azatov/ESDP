package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private FeedbackMessageRepository feedbackMessageRepository;

    @InjectMocks
    private AdminDashboardServiceImpl dashboardService;

    @Test
    void statsAreCountedInDatabase() {
        List<Object[]> revenue = new ArrayList<>();
        revenue.add(new Object[]{"KGS", new BigDecimal("15000.00")});
        revenue.add(new Object[]{"USD", new BigDecimal("120.00")});

        when(userRepository.count()).thenReturn(10L);
        when(userRepository.countByRole(User.Role.STUDENT)).thenReturn(7L);
        when(orderRepository.countByStatus(Order.OrderStatus.PENDING)).thenReturn(2L);
        when(orderRepository.countByStatus(Order.OrderStatus.PAID)).thenReturn(5L);
        when(orderRepository.sumAmountByCurrency(Order.OrderStatus.PAID)).thenReturn(revenue);
        when(enrollmentRepository.countByStatusAndAccessEndDateAfter(eq(Enrollment.Status.ACTIVE), any(LocalDateTime.class))).thenReturn(4L);
        when(feedbackMessageRepository.countByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(3L);

        AdminDashboardStats stats = dashboardService.getStats();

        assertEquals(10L, stats.getTotalUsers());
        assertEquals(7L, stats.getTotalStudents());
        assertEquals(2L, stats.getPendingOrders());
        assertEquals(5L, stats.getPaidOrders());
        assertEquals(4L, stats.getActiveEnrollments());
        assertEquals(3L, stats.getFeedbackLast7Days());
        assertEquals(new BigDecimal("15000.00"), stats.getRevenueByCurrency().get("KGS"));
        assertEquals(new BigDecimal("120.00"), stats.getRevenueByCurrency().get("USD"));
        verify(userRepository, never()).findAll();
        verify(orderRepository, never()).findAll();
    }

    @Test
    void noPaidOrdersGiveEmptyRevenue() {
        when(orderRepository.sumAmountByCurrency(Order.OrderStatus.PAID)).thenReturn(new ArrayList<>());

        AdminDashboardStats stats = dashboardService.getStats();

        assertTrue(stats.getRevenueByCurrency().isEmpty());
    }
}
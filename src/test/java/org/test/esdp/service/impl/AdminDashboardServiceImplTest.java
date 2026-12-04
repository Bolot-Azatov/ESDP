package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.AdminDashboardStats;
import org.test.esdp.model.CorporateRequest;
import org.test.esdp.model.Course;
import org.test.esdp.model.CourseTranslation;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.CorporateRequestRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.CourseTranslationRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.FeedbackMessageRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
    @Mock
    private CorporateRequestRepository corporateRequestRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private CourseTranslationRepository courseTranslationRepository;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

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

        when(userRepository.countByCreatedAtAfter(any(LocalDateTime.class))).thenReturn(6L);
        when(userRepository.countByRoleAndCreatedAtAfter(eq(User.Role.STUDENT), any(LocalDateTime.class))).thenReturn(5L);
        when(orderRepository.countByStatusAndPaidAtAfter(eq(Order.OrderStatus.PAID), any(LocalDateTime.class))).thenReturn(4L);
        when(enrollmentRepository.countByStatusAndAccessEndDateAfterAndCreatedAtAfter(
                eq(Enrollment.Status.ACTIVE), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(3L);
        when(corporateRequestRepository.countByStatus(CorporateRequest.Status.NEW)).thenReturn(1L);
        when(enrollmentRepository.countByStatusAndAccessEndDateAfterAndAssignedCuratorIsNull(
                eq(Enrollment.Status.ACTIVE), any(LocalDateTime.class))).thenReturn(2L);

        AdminDashboardStats stats = dashboardService.getStats();

        assertEquals(10L, stats.getTotalUsers());
        assertEquals(7L, stats.getTotalStudents());
        assertEquals(2L, stats.getPendingOrders());
        assertEquals(5L, stats.getPaidOrders());
        assertEquals(4L, stats.getActiveEnrollments());
        assertEquals(3L, stats.getFeedbackLast7Days());

        assertEquals(6L, stats.getNewUsersLast30Days());
        assertEquals(5L, stats.getNewStudentsLast30Days());
        assertEquals(4L, stats.getPaidOrdersLast30Days());
        assertEquals(3L, stats.getActiveEnrollmentsLast30Days());
        assertEquals(1L, stats.getNewCorporateRequests());
        assertEquals(2L, stats.getEnrollmentsWithoutCurator());

        assertEquals(new BigDecimal("15000.00"), stats.getRevenueByCurrency().get("KGS"));
        assertEquals(new BigDecimal("120.00"), stats.getRevenueByCurrency().get("USD"));
        verify(userRepository, never()).findAll();
        verify(orderRepository, never()).findAll();
        verify(enrollmentRepository, never()).findAll();
    }

    @Test
    void noPaidOrdersGiveEmptyRevenueAndZeroChart() {
        when(orderRepository.sumAmountByCurrency(Order.OrderStatus.PAID)).thenReturn(new ArrayList<>());

        AdminDashboardStats stats = dashboardService.getStats();

        assertTrue(stats.getRevenueByCurrency().isEmpty());
        assertEquals(6, stats.getMonthlyPayments().size());
        assertTrue(stats.getMonthlyPayments().stream().allMatch(b -> b.getCount() == 0 && b.getHeightPercent() == 0));
    }

    @Test
    void monthlyPaymentsChartScalesFromMaxMonthOldestToNewest() {
        YearMonth current = YearMonth.now(clock);
        when(orderRepository.countByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(0L);
        when(orderRepository.countByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID),
                eq(current.minusMonths(2).atDay(1).atStartOfDay()),
                eq(current.minusMonths(1).atDay(1).atStartOfDay()))).thenReturn(10L);
        when(orderRepository.countByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID),
                eq(current.atDay(1).atStartOfDay()),
                eq(current.plusMonths(1).atDay(1).atStartOfDay()))).thenReturn(5L);

        AdminDashboardStats stats = dashboardService.getStats();

        assertEquals(6, stats.getMonthlyPayments().size());
        assertEquals(current.minusMonths(5), stats.getMonthlyPayments().get(0).getMonth());
        assertEquals(current, stats.getMonthlyPayments().get(5).getMonth());

        assertEquals(10L, stats.getMonthlyPayments().get(3).getCount());
        assertEquals(100, stats.getMonthlyPayments().get(3).getHeightPercent());

        assertEquals(5L, stats.getMonthlyPayments().get(5).getCount());
        assertEquals(50, stats.getMonthlyPayments().get(5).getHeightPercent());
    }

    @Test
    void incompleteTranslationsAreDetected() {
        Course complete = Course.builder().title("Курс 1").build();
        complete.setId(1L);
        Course incomplete = Course.builder().title("Стрессоустойчивый мозг").build();
        incomplete.setId(2L);

        CourseTranslation ky1 = CourseTranslation.builder().course(complete).lang("ky").title("Курс 1 KY").build();
        CourseTranslation en1 = CourseTranslation.builder().course(complete).lang("en").title("Course 1").build();
        CourseTranslation ky2 = CourseTranslation.builder().course(incomplete).lang("ky").title("Курс 2 KY").build();

        when(courseRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(complete, incomplete));
        when(courseTranslationRepository.findAll()).thenReturn(List.of(ky1, en1, ky2));

        AdminDashboardStats stats = dashboardService.getStats();

        assertEquals(1L, stats.getIncompleteTranslationsCount());
        assertEquals("/admin/courses/2/translations/en", stats.getFirstIncompleteTranslationUrl());
        assertEquals("Стрессоустойчивый мозг", stats.getFirstIncompleteTranslationCourseTitle());
    }

    @Test
    void allTranslationsReadyGiveZeroIncompleteCount() {
        Course course = Course.builder().title("Курс 1").build();
        course.setId(1L);
        CourseTranslation ky = CourseTranslation.builder().course(course).lang("ky").title("Курс 1 KY").build();
        CourseTranslation en = CourseTranslation.builder().course(course).lang("en").title("Course 1").build();

        when(courseRepository.findAllByOrderBySortOrderAsc()).thenReturn(List.of(course));
        when(courseTranslationRepository.findAll()).thenReturn(List.of(ky, en));

        AdminDashboardStats stats = dashboardService.getStats();

        assertEquals(0L, stats.getIncompleteTranslationsCount());
        assertNull(stats.getFirstIncompleteTranslationUrl());
    }
}
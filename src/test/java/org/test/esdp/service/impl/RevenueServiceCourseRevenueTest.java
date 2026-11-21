package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.model.Course;
import org.test.esdp.model.Order;
import org.test.esdp.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RevenueServiceCourseRevenueTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private RevenueServiceImpl revenueService;

    @Test
    void getByCourseGroupsAndAggregatesAmountsByCurrencyAndSortsDescending() {
        Course course1 = new Course();
        course1.setTitle("Курс 1: Мозг и тело");

        Course course2 = new Course();
        course2.setTitle("Курс 2: Стресс");

        Order o1 = order(course1, "5000.00", "KGS");
        Order o2 = order(course1, "5000.00", "KGS");
        Order o3 = order(course2, "12000.00", "KGS"); // бóльшая сумма — должен быть первым после сортировки

        when(orderRepository.findByStatusAndUpdatedAtAfter(eq(Order.OrderStatus.PAID), any(LocalDateTime.class)))
                .thenReturn(List.of(o1, o2, o3));

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertEquals(2, rows.size());

        assertEquals("Курс 2: Стресс", rows.get(0).getCourseTitle());
        assertEquals(1, rows.get(0).getOrders());
        assertEquals(new BigDecimal("12000.00"), rows.get(0).getAmounts().get("KGS"));

        assertEquals("Курс 1: Мозг и тело", rows.get(1).getCourseTitle());
        assertEquals(2, rows.get(1).getOrders());
        assertEquals(new BigDecimal("10000.00"), rows.get(1).getAmounts().get("KGS"));
    }

    @Test
    void getByCourseEmptyOrdersReturnsEmptyList() {
        when(orderRepository.findByStatusAndUpdatedAtAfter(eq(Order.OrderStatus.PAID), any(LocalDateTime.class)))
                .thenReturn(List.of());

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertTrue(rows.isEmpty());
    }

    private Order order(Course course, String amount, String currency) {
        Order o = Order.builder()
                .course(course)
                .amount(new BigDecimal(amount))
                .currency(currency)
                .status(Order.OrderStatus.PAID)
                .build();
        o.setUpdatedAt(LocalDateTime.now());
        return o;
    }
}
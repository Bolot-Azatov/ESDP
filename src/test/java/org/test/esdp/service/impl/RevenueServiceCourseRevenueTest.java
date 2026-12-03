package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.dto.RevenueProductRow;
import org.test.esdp.model.Course;
import org.test.esdp.model.Order;
import org.test.esdp.model.Product;
import org.test.esdp.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RevenueServiceCourseRevenueTest {

    @Mock
    private OrderRepository orderRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private RevenueServiceImpl revenueService;

    @Test
    void getByCourseGroupsAndAggregatesAmountsByCurrencyAndSortsDescending() {
        Course course1 = course(1L, "Курс 1: Мозг и тело");
        Course course2 = course(2L, "Курс 2: Стресс");

        LocalDateTime paidAt = LocalDateTime.now(clock);
        Order o1 = order(course1, "5000.00", "KGS", paidAt);
        Order o2 = order(course1, "5000.00", "KGS", paidAt);
        Order o3 = order(course2, "12000.00", "KGS", paidAt);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of(o1, o2, o3));

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertEquals(2, rows.size());

        assertEquals(2L, rows.get(0).getCourseId());
        assertEquals("Курс 2: Стресс", rows.get(0).getCourseTitle());
        assertEquals(1, rows.get(0).getOrders());
        assertEquals(new BigDecimal("12000.00"), rows.get(0).getAmounts().get("KGS"));

        assertEquals(1L, rows.get(1).getCourseId());
        assertEquals("Курс 1: Мозг и тело", rows.get(1).getCourseTitle());
        assertEquals(2, rows.get(1).getOrders());
        assertEquals(new BigDecimal("10000.00"), rows.get(1).getAmounts().get("KGS"));
    }

    @Test
    void sameNamedCoursesWithDifferentIdsStaySeparateRows() {
        Course first = course(10L, "Восстановление");
        Course second = course(20L, "Восстановление");
        LocalDateTime paidAt = LocalDateTime.now(clock);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of(
                        order(first, "3000.00", "KGS", paidAt),
                        order(second, "7000.00", "KGS", paidAt)
                ));

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertEquals(2, rows.size());
        assertEquals(20L, rows.get(0).getCourseId());
        assertEquals("Восстановление", rows.get(0).getCourseTitle());
        assertEquals(new BigDecimal("7000.00"), rows.get(0).getAmounts().get("KGS"));

        assertEquals(10L, rows.get(1).getCourseId());
        assertEquals("Восстановление", rows.get(1).getCourseTitle());
        assertEquals(new BigDecimal("3000.00"), rows.get(1).getAmounts().get("KGS"));
    }

    @Test
    void sortsByBaseCurrencyKgsFirstThenByTitleWithoutComparingDifferentCurrencies() {
        Course onlyUsd = course(1L, "Базовый USD");
        Course kgsBig = course(2L, "Курс KGS большой");
        Course onlyRub = course(3L, "Альфа RUB");
        Course kgsSmallPlusUsd = course(4L, "Курс KGS + USD");
        LocalDateTime paidAt = LocalDateTime.now(clock);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of(
                        order(onlyUsd, "100.00", "USD", paidAt),
                        order(kgsBig, "50000.00", "KGS", paidAt),
                        order(onlyRub, "90000.00", "RUB", paidAt),
                        order(kgsSmallPlusUsd, "10000.00", "KGS", paidAt),
                        order(kgsSmallPlusUsd, "50.00", "USD", paidAt)
                ));

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertEquals(4, rows.size());
        assertEquals(2L, rows.get(0).getCourseId());
        assertEquals(4L, rows.get(1).getCourseId());
        assertEquals(3L, rows.get(2).getCourseId());
        assertEquals(1L, rows.get(3).getCourseId());
    }

    @Test
    void courseRevenueUsesSameTwelveCalendarMonthsAndMatchesMonthlyTotal() {
        YearMonth current = YearMonth.now(clock);
        Course c1 = course(1L, "Курс 1");
        Course c2 = course(2L, "Курс 2");

        List<Order> orders = List.of(
                order(c1, "5000.00", "KGS", current.minusMonths(11).atDay(1).atStartOfDay()),
                order(c2, "3000.00", "KGS", current.atDay(1).atTime(3, 0)),
                order(c1, "40.00", "USD", current.atDay(1).atTime(4, 0))
        );

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any())).thenReturn(orders);

        List<RevenueCourseRow> courseRows = revenueService.getByCourse();
        RevenueMonthRow monthlyTotal = revenueService.getTotal(revenueService.getMonthly());

        ArgumentCaptor<LocalDateTime> from = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> to = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(orderRepository, times(2))
                .findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                        eq(Order.OrderStatus.PAID), from.capture(), to.capture());

        assertEquals(from.getAllValues().get(0), from.getAllValues().get(1));
        assertEquals(to.getAllValues().get(0), to.getAllValues().get(1));
        assertEquals(current.minusMonths(11).atDay(1).atStartOfDay(), from.getAllValues().get(0));
        assertEquals(current.plusMonths(1).atDay(1).atStartOfDay(), to.getAllValues().get(0));

        int totalCourseOrders = courseRows.stream().mapToInt(RevenueCourseRow::getOrders).sum();
        BigDecimal totalCourseKgs = courseRows.stream()
                .map(r -> r.getAmounts().getOrDefault("KGS", BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCourseUsd = courseRows.stream()
                .map(r -> r.getAmounts().getOrDefault("USD", BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(monthlyTotal.getOrders(), totalCourseOrders);
        assertEquals(monthlyTotal.getAmounts().get("KGS"), totalCourseKgs);
        assertEquals(monthlyTotal.getAmounts().get("USD"), totalCourseUsd);
    }

    @Test
    void getByCourseEmptyOrdersReturnsEmptyList() {
        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of());

        List<RevenueCourseRow> rows = revenueService.getByCourse();

        assertTrue(rows.isEmpty());
    }

    @Test
    void getByProductGroupsAggregatesAndIgnoresCourses() {
        Course course = course(1L, "Курс 1");
        Product p1 = product(10L, "Гайд по сну", Product.ProductType.GUIDE);
        Product p2 = product(20L, "Интенсив", Product.ProductType.INTENSIVE);

        LocalDateTime paidAt = LocalDateTime.now(clock);
        Order courseOrder = order(course, "5000.00", "KGS", paidAt);
        Order o1 = productOrder(p1, "1000.00", "KGS", paidAt);
        Order o2 = productOrder(p1, "1000.00", "KGS", paidAt);
        Order o3 = productOrder(p2, "3500.00", "KGS", paidAt);

        when(orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                eq(Order.OrderStatus.PAID), any(), any()))
                .thenReturn(List.of(courseOrder, o1, o2, o3));

        List<RevenueCourseRow> courseRows = revenueService.getByCourse();
        List<RevenueProductRow> productRows = revenueService.getByProduct();

        assertEquals(1, courseRows.size());
        assertEquals(2, productRows.size());

        assertEquals(20L, productRows.get(0).getProductId());
        assertEquals(Product.ProductType.INTENSIVE, productRows.get(0).getProductType());
        assertEquals(new BigDecimal("3500.00"), productRows.get(0).getAmounts().get("KGS"));

        assertEquals(10L, productRows.get(1).getProductId());
        assertEquals(2, productRows.get(1).getOrders());
        assertEquals(new BigDecimal("2000.00"), productRows.get(1).getAmounts().get("KGS"));
    }

    private Product product(Long id, String title, Product.ProductType type) {
        Product product = new Product();
        product.setId(id);
        product.setTitle(title);
        product.setProductType(type);
        return product;
    }

    private Order productOrder(Product product, String amount, String currency, LocalDateTime paidAt) {
        Order o = Order.builder()
                .product(product)
                .amount(new BigDecimal(amount))
                .currency(currency)
                .status(Order.OrderStatus.PAID)
                .paidAt(paidAt)
                .build();
        o.setUpdatedAt(paidAt);
        return o;
    }

    private Course course(Long id, String title) {
        Course course = new Course();
        course.setId(id);
        course.setTitle(title);
        return course;
    }

    private Order order(Course course, String amount, String currency, LocalDateTime paidAt) {
        Order o = Order.builder()
                .course(course)
                .amount(new BigDecimal(amount))
                .currency(currency)
                .status(Order.OrderStatus.PAID)
                .paidAt(paidAt)
                .build();
        o.setUpdatedAt(paidAt);
        return o;
    }
}
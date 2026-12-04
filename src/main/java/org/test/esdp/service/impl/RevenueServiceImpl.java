package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.dto.RevenueMonthComparison;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.dto.RevenueProductRow;
import org.test.esdp.model.Course;
import org.test.esdp.model.Order;
import org.test.esdp.model.Product;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.RevenueService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RevenueServiceImpl implements RevenueService {

    private static final int MONTHS = 12;
    private static final String BASE_CURRENCY = "KGS";

    private final OrderRepository orderRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<RevenueMonthRow> getMonthly() {
        YearMonth current = YearMonth.now(clock);
        List<RevenueMonthRow> rows = new ArrayList<>();
        for (int i = 0; i < MONTHS; i++) {
            rows.add(new RevenueMonthRow(current.minusMonths(i)));
        }

        LocalDateTime from = periodStart(current);
        LocalDateTime to = periodEnd(current);
        for (Order order : orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                Order.OrderStatus.PAID, from, to)) {
            if (order.getPaidAt() == null) {
                continue;
            }
            long index = ChronoUnit.MONTHS.between(YearMonth.from(order.getPaidAt()), current);
            if (index >= 0 && index < MONTHS) {
                rows.get((int) index).addOrder(order.getCurrency(), order.getAmount());
            }
        }
        return rows;
    }

    @Override
    public RevenueMonthRow getTotal(List<RevenueMonthRow> rows) {
        RevenueMonthRow total = new RevenueMonthRow(null);
        for (RevenueMonthRow row : rows) {
            total.addRow(row);
        }
        return total;
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueMonthComparison getMonthComparison() {
        List<RevenueMonthRow> months = getMonthly();
        RevenueMonthRow currentMonth = months.get(0);
        RevenueMonthRow previousMonth = months.get(1);
        return new RevenueMonthComparison(currentMonth, previousMonth);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevenueCourseRow> getByCourse() {
        YearMonth current = YearMonth.now(clock);
        LocalDateTime from = periodStart(current);
        LocalDateTime to = periodEnd(current);

        List<Order> paidOrders = orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                Order.OrderStatus.PAID, from, to);

        Map<Long, RevenueCourseRow> byCourse = new LinkedHashMap<>();
        for (Order order : paidOrders) {
            if (order.getPaidAt() == null || order.getCourse() == null) {
                continue;
            }
            Course course = order.getCourse();
            RevenueCourseRow row = byCourse.computeIfAbsent(
                    course.getId(),
                    id -> new RevenueCourseRow(id, course.getTitle())
            );
            row.addOrder(order.getAmount(), order.getCurrency());
        }

        List<RevenueCourseRow> rows = new ArrayList<>(byCourse.values());
        rows.sort(
                Comparator.comparing(
                                (RevenueCourseRow row) -> row.getAmounts().getOrDefault(BASE_CURRENCY, BigDecimal.ZERO),
                                Comparator.reverseOrder()
                        )
                        .thenComparing(RevenueCourseRow::getCourseTitle, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(RevenueCourseRow::getCourseId, Comparator.nullsLast(Comparator.naturalOrder()))
        );
        return rows;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevenueProductRow> getByProduct() {
        YearMonth current = YearMonth.now(clock);
        LocalDateTime from = periodStart(current);
        LocalDateTime to = periodEnd(current);

        List<Order> paidOrders = orderRepository.findByStatusAndPaidAtGreaterThanEqualAndPaidAtLessThan(
                Order.OrderStatus.PAID, from, to);

        Map<Long, RevenueProductRow> byProduct = new LinkedHashMap<>();
        for (Order order : paidOrders) {
            if (order.getPaidAt() == null || order.getProduct() == null) {
                continue;
            }
            Product product = order.getProduct();
            RevenueProductRow row = byProduct.computeIfAbsent(
                    product.getId(),
                    id -> new RevenueProductRow(id, product.getTitle(), product.getProductType())
            );
            row.addOrder(order.getAmount(), order.getCurrency());
        }

        List<RevenueProductRow> rows = new ArrayList<>(byProduct.values());
        rows.sort(
                Comparator.comparing(
                                (RevenueProductRow row) -> row.getAmounts().getOrDefault(BASE_CURRENCY, BigDecimal.ZERO),
                                Comparator.reverseOrder()
                        )
                        .thenComparing(RevenueProductRow::getProductTitle, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(RevenueProductRow::getProductId, Comparator.nullsLast(Comparator.naturalOrder()))
        );
        return rows;
    }

    private LocalDateTime periodStart(YearMonth current) {
        return current.minusMonths(MONTHS - 1).atDay(1).atStartOfDay();
    }

    private LocalDateTime periodEnd(YearMonth current) {
        return current.plusMonths(1).atDay(1).atStartOfDay();
    }
}
package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.RevenueCourseRow;
import org.test.esdp.dto.RevenueMonthComparison;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.model.Order;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.RevenueService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RevenueServiceImpl implements RevenueService {

    private static final int MONTHS = 12;

    private final OrderRepository orderRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<RevenueMonthRow> getMonthly() {
        YearMonth current = YearMonth.now();
        List<RevenueMonthRow> rows = new ArrayList<>();
        for (int i = 0; i < MONTHS; i++) {
            rows.add(new RevenueMonthRow(current.minusMonths(i)));
        }

        LocalDateTime from = current.minusMonths(MONTHS - 1).atDay(1).atStartOfDay().minusSeconds(1);
        for (Order order : orderRepository.findByStatusAndUpdatedAtAfter(Order.OrderStatus.PAID, from)) {
            if (order.getUpdatedAt() == null) {
                continue;
            }
            long index = ChronoUnit.MONTHS.between(YearMonth.from(order.getUpdatedAt()), current);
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

        return new RevenueMonthComparison(
                currentMonth,
                previousMonth
        );
    }


    @Override
    @Transactional(readOnly = true)
    public List<RevenueCourseRow> getByCourse() {
        LocalDateTime from = LocalDateTime.now().minusMonths(12);
        List<Order> paidOrders = orderRepository.findByStatusAndUpdatedAtAfter(Order.OrderStatus.PAID, from);

        List<RevenueCourseRow> rows = new ArrayList<>();

        for (Order order : paidOrders) {
            String courseTitle = order.getCourse().getTitle();
            BigDecimal amount = order.getAmount();
            String currency = order.getCurrency();

            RevenueCourseRow targetRow = null;
            for (RevenueCourseRow row : rows) {
                if (row.getCourseTitle().equals(courseTitle)) {
                    targetRow = row;
                    break;
                }
            }

            if (targetRow == null) {
                targetRow = new RevenueCourseRow(courseTitle);
                rows.add(targetRow);
            }

            targetRow.addOrder(amount, currency);
        }

        for (int i = 1; i < rows.size(); i++) {
            RevenueCourseRow key = rows.get(i);
            int j = i - 1;

            while (j >= 0 && compareRows(rows.get(j), key) < 0) {
                rows.set(j + 1, rows.get(j));
                j = j - 1;
            }
            rows.set(j + 1, key);
        }

        return rows;
    }

    private int compareRows(RevenueCourseRow a, RevenueCourseRow b) {
        BigDecimal sumA = getFirstAmount(a);
        BigDecimal sumB = getFirstAmount(b);
        return sumA.compareTo(sumB);
    }

    private BigDecimal getFirstAmount(RevenueCourseRow row) {
        for (BigDecimal val : row.getAmounts().values()) {
            return val;
        }
        return BigDecimal.ZERO;
    }
}

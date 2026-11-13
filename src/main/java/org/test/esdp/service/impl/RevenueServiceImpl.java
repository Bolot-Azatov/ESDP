package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.RevenueMonthRow;
import org.test.esdp.model.Order;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.RevenueService;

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
}

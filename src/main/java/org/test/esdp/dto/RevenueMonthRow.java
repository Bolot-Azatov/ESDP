package org.test.esdp.dto;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.TreeMap;

@Getter
public class RevenueMonthRow {

    private final YearMonth month;

    private int orders;

    private final Map<String, BigDecimal> amounts = new TreeMap<>();

    public RevenueMonthRow(YearMonth month) {
        this.month = month;
    }

    public void addOrder(String currency, BigDecimal amount) {
        orders++;
        addAmount(currency, amount);
    }

    public void addRow(RevenueMonthRow row) {
        orders += row.getOrders();
        for (Map.Entry<String, BigDecimal> entry : row.getAmounts().entrySet()) {
            addAmount(entry.getKey(), entry.getValue());
        }
    }

    private void addAmount(String currency, BigDecimal amount) {
        BigDecimal current = amounts.get(currency);
        amounts.put(currency, current == null ? amount : current.add(amount));
    }
}

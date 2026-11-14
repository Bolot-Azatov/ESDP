package org.test.esdp.dto;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Getter
public class RevenueCourseRow {

    private final String courseTitle;

    private int orders;

    private final Map<String, BigDecimal> amounts = new TreeMap<>();

    public RevenueCourseRow(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public void addOrder(BigDecimal amount, String currency) {
        orders++;
        BigDecimal current = amounts.get(currency);
        amounts.put(currency, current == null ? amount : current.add(amount));
    }
}

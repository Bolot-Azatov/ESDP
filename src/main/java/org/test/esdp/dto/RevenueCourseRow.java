package org.test.esdp.dto;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Getter
public class RevenueCourseRow {

    private final Long courseId;
    private final String courseTitle;
    private int orders;
    private final Map<String, BigDecimal> amounts = new TreeMap<>();

    public RevenueCourseRow(Long courseId, String courseTitle) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
    }

    public void addOrder(BigDecimal amount, String currency) {
        orders++;
        BigDecimal current = amounts.get(currency);
        amounts.put(currency, current == null ? amount : current.add(amount));
    }
}
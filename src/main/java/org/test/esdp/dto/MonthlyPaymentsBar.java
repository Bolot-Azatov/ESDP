package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.YearMonth;

@Getter
@AllArgsConstructor
public class MonthlyPaymentsBar {

    private YearMonth month;
    private long count;
    private int heightPercent;
}
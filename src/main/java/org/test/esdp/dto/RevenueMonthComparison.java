
package org.test.esdp.dto;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

@Getter
public class RevenueMonthComparison {

    private final Map<String, BigDecimal> currentAmounts;
    private final Map<String, BigDecimal> previousAmounts;
    private final Map<String, BigDecimal> changesPercent;

    public RevenueMonthComparison(
            RevenueMonthRow current,
            RevenueMonthRow previous
    ) {
        this.currentAmounts =
                new TreeMap<>(current.getAmounts());

        this.previousAmounts =
                new TreeMap<>(previous.getAmounts());

        this.changesPercent = new TreeMap<>();

        Set<String> currencies = new TreeSet<>();
        currencies.addAll(currentAmounts.keySet());
        currencies.addAll(previousAmounts.keySet());

        for (String currency : currencies) {
            BigDecimal currentAmount = currentAmounts.getOrDefault(
                    currency, BigDecimal.ZERO
            );

            BigDecimal previousAmount = previousAmounts.getOrDefault(
                    currency, BigDecimal.ZERO
            );

            if (previousAmount.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            BigDecimal percent = currentAmount
                    .subtract(previousAmount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            previousAmount,
                            1,
                            RoundingMode.HALF_UP
                    );

            changesPercent.put(currency, percent);
        }
    }
}

package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StateComparisonView {

    private StatePeriodAverage currentWeek;
    private StatePeriodAverage previousWeek;
}
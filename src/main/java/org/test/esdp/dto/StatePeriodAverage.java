package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StatePeriodAverage {

    private Double energy;
    private Double clarity;
    private Double stress;
    private Double sleep;
    private Double overall;
    private int daysCount;
}
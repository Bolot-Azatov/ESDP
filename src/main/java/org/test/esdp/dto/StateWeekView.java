package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Getter
@AllArgsConstructor
public class StateWeekView {

    private static final DateTimeFormatter LABEL_FORMAT = DateTimeFormatter.ofPattern("dd.MM");

    private LocalDate weekStart;
    private LocalDate weekEnd;
    private Double average;

    public String getLabel() {
        return weekStart.format(LABEL_FORMAT);
    }
}

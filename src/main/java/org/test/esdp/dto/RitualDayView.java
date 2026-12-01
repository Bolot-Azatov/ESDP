package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class RitualDayView {

    private LocalDate date;
    private String dayName;
    private boolean completed;
    private boolean today;
    private boolean future;

    public int getDayOfWeek() {
        return date != null ? date.getDayOfWeek().getValue() : 1;
    }
}
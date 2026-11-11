package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RitualWeekView {

    private Long ritualId;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String instructions;
    private int targetFrequency;
    private int completedCount;
    private boolean doneToday;
    private List<RitualDayView> days;
}
package org.test.esdp.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProgressSummary {

    private Integer learningPercent;

    private Integer practicePercent;

    private int practiceApproved;

    private int practiceTotal;

    private Integer quizPercent;

    private int quizTaken;

    private int quizTotal;

    private Integer ritualPercent;

    private int ritualDone;

    private int ritualPlanned;

    private Double stateCurrent;

    private Double stateFirst;

    private List<ModuleProgressView> modules;

    private List<StateWeekView> stateWeeks;
}

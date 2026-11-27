package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.SupportThread;

import java.util.List;

@Getter
@AllArgsConstructor
public class CuratorDashboardView {

    private int studentsCount;

    private int submissionsWaitingCount;

    private long questionsWaitingCount;

    private List<SubmissionRowView> latestSubmissions;

    private List<SupportThread> latestQuestions;

    private boolean admin;
}

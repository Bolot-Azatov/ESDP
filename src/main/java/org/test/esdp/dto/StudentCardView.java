package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Enrollment;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class StudentCardView {

    private String studentName;

    private String studentEmail;

    private String studentPhone;

    private String courseTitle;

    private int percent;

    private LocalDateTime accessEndDate;

    private Enrollment.Status status;

    private List<ModuleView> modules;

    private List<Long> completedItemIds;

    private List<SubmissionRow> submissions;

    private List<DiagnosticSubmissionRowView> diagnosticSubmissions;
}
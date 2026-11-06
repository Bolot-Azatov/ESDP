package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.DiagnosticLevel;
import org.test.esdp.model.DiagnosticSubmission;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class DiagnosticSubmissionRowView {

    private Long id;

    private String itemTitle;

    private String moduleTitle;

    private int totalScore;

    private int maxScore;

    private DiagnosticLevel level;

    private LocalDateTime createdAt;

    public static DiagnosticSubmissionRowView from(DiagnosticSubmission submission) {
        return new DiagnosticSubmissionRowView(
                submission.getId(),
                submission.getModuleItem().getTitle(),
                submission.getModuleItem().getModule().getTitle(),
                submission.getTotalScore(),
                submission.getMaxScore(),
                submission.getLevel(),
                submission.getCreatedAt()
        );
    }
}

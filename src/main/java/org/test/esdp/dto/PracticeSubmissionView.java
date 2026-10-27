package org.test.esdp.dto;

import lombok.Builder;
import lombok.Getter;
import org.test.esdp.model.PracticeSubmission;

import java.time.LocalDateTime;

@Getter
@Builder
public class PracticeSubmissionView {
    private Long id;
    private String studentAnswer;
    private PracticeSubmission.ReviewStatus status;
    private String curatorFeedback;
    private LocalDateTime reviewedAt;

    public static PracticeSubmissionView from(PracticeSubmission submission) {
        if (submission == null) {
            return null;
        }
        return PracticeSubmissionView.builder()
                .id(submission.getId())
                .studentAnswer(submission.getStudentAnswer())
                .status(submission.getStatus())
                .curatorFeedback(submission.getCuratorFeedback())
                .reviewedAt(submission.getReviewedAt())
                .build();
    }
}
package org.test.esdp.dto;

import lombok.Builder;
import lombok.Getter;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;

import java.time.LocalDateTime;

// Строка реестра «Мои практики» (128.1)
@Getter
@Builder
public class StudentPracticeRowView {

    private Long submissionId;
    private Long courseId;
    private String courseTitle;
    private Long itemId;
    private String itemTitle;
    private PracticeSubmission.ReviewStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private String studentAnswer;
    private String curatorFeedback;
    private String curatorName;
    private boolean feedbackViewed;

    public static StudentPracticeRowView from(PracticeSubmission submission) {
        ModuleItem item = submission.getModuleItem();
        Course course = item.getModule().getCourse();
        User curator = submission.getReviewedBy();

        return StudentPracticeRowView.builder()
                .submissionId(submission.getId())
                .courseId(course.getId())
                .courseTitle(course.getTitle())
                .itemId(item.getId())
                .itemTitle(item.getTitle())
                .status(submission.getStatus())
                .submittedAt(submission.getCreatedAt())
                .reviewedAt(submission.getReviewedAt())
                .studentAnswer(submission.getStudentAnswer())
                .curatorFeedback(submission.getCuratorFeedback())
                .curatorName(curator != null ? curator.getFirstName() + " " + curator.getLastName() : null)
                .feedbackViewed(submission.isFeedbackViewed())
                .build();
    }
}

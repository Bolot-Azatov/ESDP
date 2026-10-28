package org.test.esdp.dto;

import lombok.Builder;
import lombok.Getter;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;

import java.time.LocalDateTime;

@Getter
@Builder
public class SubmissionRowView {

    private Long id;
    private LocalDateTime createdAt;
    private String studentName;
    private String studentEmail;
    private String courseTitle;
    private String moduleTitle;
    private int moduleNumber;
    private String itemTitle;
    private PracticeSubmission.ReviewStatus status;

    public static SubmissionRowView from(PracticeSubmission submission) {
        if (submission == null) {
            return null;
        }

        User student = (submission.getEnrollment() != null) ? submission.getEnrollment().getUser() : null;
        ModuleItem item = submission.getModuleItem();
        Module module = (item != null) ? item.getModule() : null;

        return SubmissionRowView.builder()
                .id(submission.getId())
                .createdAt(submission.getCreatedAt())
                .studentName(student != null ? student.getFirstName() + " " + student.getLastName() : "—")
                .studentEmail(student != null ? student.getEmail() : "—")
                .courseTitle(module != null && module.getCourse() != null ? module.getCourse().getTitle() : "—")
                .moduleTitle(module != null ? module.getTitle() : "—")
                .moduleNumber(module != null && module.getOrderIndex() != null ? module.getOrderIndex() : 0)
                .itemTitle(item != null ? item.getTitle() : "—")
                .status(submission.getStatus())
                .build();
    }
}
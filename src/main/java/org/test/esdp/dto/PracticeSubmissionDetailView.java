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
public class PracticeSubmissionDetailView {

    private Long id;
    private LocalDateTime createdAt;
    private String studentName;
    private String studentEmail;
    // Для ссылки на карточку ученика со страницы проверки (25)
    private Long enrollmentId;
    private String courseTitle;
    private Long courseId;
    private String moduleTitle;
    private int moduleNumber;
    private String itemTitle;
    private Long itemId;
    private String taskCondition;
    private String studentAnswer;
    private PracticeSubmission.ReviewStatus status;
    private String curatorFeedback;
    private LocalDateTime reviewedAt;

    public static PracticeSubmissionDetailView from(PracticeSubmission submission) {
        if (submission == null) {
            return null;
        }

        User student = (submission.getEnrollment() != null) ? submission.getEnrollment().getUser() : null;
        ModuleItem item = submission.getModuleItem();
        Module module = (item != null) ? item.getModule() : null;

        return PracticeSubmissionDetailView.builder()
                .id(submission.getId())
                .createdAt(submission.getCreatedAt())
                .studentName(student != null ? student.getFirstName() + " " + student.getLastName() : "—")
                .studentEmail(student != null ? student.getEmail() : "—")
                .enrollmentId(submission.getEnrollment() != null ? submission.getEnrollment().getId() : null)
                .courseTitle(module != null && module.getCourse() != null ? module.getCourse().getTitle() : "—")
                .courseId(module != null && module.getCourse() != null ? module.getCourse().getId() : null)
                .moduleTitle(module != null ? module.getTitle() : "—")
                .moduleNumber(module != null && module.getOrderIndex() != null ? module.getOrderIndex() : 0)
                .itemTitle(item != null ? item.getTitle() : "—")
                .itemId(item != null ? item.getId() : null)
                .taskCondition(item != null && item.getContent() != null ? item.getContent() : "Задание без дополнительного описания.")
                .studentAnswer(submission.getStudentAnswer())
                .status(submission.getStatus())
                .curatorFeedback(submission.getCuratorFeedback())
                .reviewedAt(submission.getReviewedAt())
                .build();
    }
}
package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "practice_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticeSubmission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem moduleItem;

    @Column(name = "student_answer", columnDefinition = "TEXT", nullable = false)
    private String studentAnswer;

    @Column(name = "attachment_url")
    private String attachmentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ReviewStatus status = ReviewStatus.SUBMITTED;

    @Column(name = "curator_feedback", columnDefinition = "TEXT")
    private String curatorFeedback;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_curator_id")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    // false — куратор оставил рецензию, а ученик её ещё не открыл (128.5)
    @Column(name = "is_feedback_viewed", nullable = false)
    @Builder.Default
    private boolean feedbackViewed = true;

    public enum ReviewStatus {
        SUBMITTED,
        REVISION_NEEDED,
        APPROVED,
        REJECTED
    }
}
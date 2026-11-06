package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;
import org.test.esdp.model.BaseEntity;

@Entity
@Table(name = "diagnostic_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosticSubmission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem moduleItem;

    @Column(name = "total_score")
    private Integer totalScore;

    @Column(name = "answers_payload", columnDefinition = "TEXT")
    private String answersPayload;

    @Column(name = "max_score", nullable = false)
    private Integer maxScore;

    public DiagnosticLevel getLevel() {
        return DiagnosticLevel.of(totalScore, maxScore);
    }
}
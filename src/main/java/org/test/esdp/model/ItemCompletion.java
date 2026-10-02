package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;
import org.test.esdp.model.BaseEntity;

import java.time.LocalDateTime;

@Entity
@Table(name = "item_completions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"enrollment_id", "module_item_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCompletion extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem moduleItem;

    @Column(name = "is_completed", nullable = false)
    @Builder.Default
    private Boolean isCompleted = false;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

}
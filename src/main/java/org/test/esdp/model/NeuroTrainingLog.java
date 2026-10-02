package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;
import org.test.esdp.model.BaseEntity;

@Entity
@Table(name = "neuro_training_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NeuroTrainingLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem moduleItem;

    @Column(nullable = false)
    private Integer score;

    @Column(name = "reaction_time_ms")
    private Integer reactionTimeMs;

    @Column(name = "accuracy_percentage")
    private Double accuracyPercentage;
}
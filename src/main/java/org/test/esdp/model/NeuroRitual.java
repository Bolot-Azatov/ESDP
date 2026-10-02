package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "neuro_rituals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NeuroRitual extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem moduleItem;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(name = "target_frequency_per_week")
    @Builder.Default
    private Integer targetFrequencyPerWeek = 7;
}
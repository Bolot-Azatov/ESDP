package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "state_assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateAssessment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "assessment_date", nullable = false)
    private LocalDate assessmentDate;

    @Column(name = "stress_level", nullable = false)
    private Integer stressLevel;

    @Column(name = "mental_clarity", nullable = false)
    private Integer mentalClarity;

    @Column(name = "energy_level", nullable = false)
    private Integer energyLevel;

    @Column(name = "sleep_quality", nullable = false)
    private Integer sleepQuality;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
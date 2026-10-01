package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "neuro_ritual_logs", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "ritual_id", "log_date"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NeuroRitualLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ritual_id", nullable = false)
    private NeuroRitual ritual;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted;

    @Column(columnDefinition = "TEXT")
    private String note;
}
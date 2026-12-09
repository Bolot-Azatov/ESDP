package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;
import org.test.esdp.model.BaseEntity;

import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
@UniqueConstraint(columnNames = {"course_id", "user_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_curator_id")
    private User assignedCurator;

    @Column(name = "access_start_date", nullable = false)
    private LocalDateTime accessStartDate;

    @Column(name = "access_end_date", nullable = false)
    private LocalDateTime accessEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private SourceType sourceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_opened_item_id")
    private ModuleItem lastOpenedItem;

    public enum SourceType {
        PURCHASE,
        CORPORATE,
        GIFT,
        MANUAL
    }

    public enum Status {
        ACTIVE,
        EXPIRED,
        BLOCKED
    }
}
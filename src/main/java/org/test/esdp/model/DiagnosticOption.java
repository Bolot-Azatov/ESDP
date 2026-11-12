package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "diagnostic_options")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosticOption extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private DiagnosticQuestion question;

    @Column(nullable = false, length = 500)
    private String text;

    @Column(nullable = false)
    private Integer score;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;
}

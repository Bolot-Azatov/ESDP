package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "course_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseTranslation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 5)
    private String lang;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;
}

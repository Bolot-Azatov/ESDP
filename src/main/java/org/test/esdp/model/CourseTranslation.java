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

    @Column(columnDefinition = "TEXT")
    private String audience;

    @Column(columnDefinition = "TEXT")
    private String problems;

    @Column(columnDefinition = "TEXT")
    private String results;

    @Column(name = "format_info")
    private String formatInfo;

    @Column(name = "duration_info")
    private String durationInfo;

    @Column(name = "materials_info", columnDefinition = "TEXT")
    private String materialsInfo;

    @Column(name = "curator_info", columnDefinition = "TEXT")
    private String curatorInfo;

    @Column(name = "certificate_rules", columnDefinition = "TEXT")
    private String certificateRules;
}

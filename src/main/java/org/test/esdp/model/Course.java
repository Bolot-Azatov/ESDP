package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "cover_url")
    private String coverUrl;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String currency = "KGS";

    @Column(name = "access_duration_days", nullable = false)
    private Integer accessDurationDays;

    @Column(name = "is_published", nullable = false)
    @Builder.Default
    private Boolean isPublished = false;

    @Column(name = "audience", columnDefinition = "TEXT")
    private String audience;

    @Column(name = "problems", columnDefinition = "TEXT")
    private String problems;

    @Column(name = "results", columnDefinition = "TEXT")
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

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Module> modules = new ArrayList<>();
}
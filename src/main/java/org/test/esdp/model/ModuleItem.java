package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "module_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModuleItem extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 30)
    private ItemType itemType;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "attachment_url")
    private String attachmentUrl;

    @Column(name = "is_mandatory", nullable = false)
    @Builder.Default
    private Boolean isMandatory = true;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    public enum ItemType {
        INTRODUCTION,
        THEORY,
        PRACTICE,
        NEURO_RITUAL,
        NEURO_TRAINING,
        DIAGNOSTIC,
        MATERIAL_PDF,
        CONTROL,
        FEEDBACK,
        COMPLETION
    }
}

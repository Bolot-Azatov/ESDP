package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "module_item_translations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModuleItemTranslation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id", nullable = false)
    private ModuleItem item;

    @Column(nullable = false, length = 5)
    private String lang;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "attachment_url")
    private String attachmentUrl;
}

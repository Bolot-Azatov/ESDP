package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "site_pages", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"slug", "lang"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SitePage extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String slug;

    @Column(nullable = false, length = 5)
    private String lang;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;
}

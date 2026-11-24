package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Category{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 350)
    private String title;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;


}

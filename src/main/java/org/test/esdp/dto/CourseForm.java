package org.test.esdp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class CourseForm {

    @NotNull(message = "{admin.validation.category.required}")
    private Long categoryId;

    @NotBlank(message = "{admin.validation.course.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    @Pattern(regexp = "[^<>*_#`\\r\\n]*", message = "{admin.validation.title.plain}")
    private String title;

    private String description;

    @Size(max = 255, message = "{admin.validation.cover.size}")
    private String coverUrl;

    @NotNull(message = "{admin.validation.price.required}")
    @DecimalMin(value = "0", message = "{admin.validation.price.min}")
    private BigDecimal price;

    @NotBlank(message = "{admin.validation.currency.required}")
    @Pattern(regexp = "KGS|RUB|USD", message = "{admin.validation.currency.pattern}")
    private String currency = "KGS";

    @NotNull(message = "{admin.validation.access.required}")
    @Min(value = 1, message = "{admin.validation.access.min}")
    private Integer accessDurationDays;

    private Boolean isPublished = false;

    @Min(value = 0, message = "{admin.validation.sortOrder.min}")
    private Integer sortOrder = 0;

    private String audience;

    private String problems;

    private String results;

    @Size(max = 255, message = "{admin.validation.format.size}")
    private String formatInfo;

    @Size(max = 255, message = "{admin.validation.duration.size}")
    private String durationInfo;

    private String materialsInfo;

    private String curatorInfo;

    private String certificateRules;
}
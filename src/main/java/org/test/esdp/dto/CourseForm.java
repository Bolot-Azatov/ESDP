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

    @NotNull(message = "Выберите категорию")
    private Long categoryId;

    @NotBlank(message = "Введите название курса")
    @Size(max = 255, message = "Название не длиннее 255 символов")
    @Pattern(regexp = "[^<>*_#`\\r\\n]*", message = "Название — обычный текст без форматирования: нельзя использовать < > * _ # ` и переносы строк")
    private String title;

    private String description;

    @Size(max = 255, message = "Ссылка на обложку не длиннее 255 символов")
    private String coverUrl;

    @NotNull(message = "Введите цену")
    @DecimalMin(value = "0", message = "Цена не может быть отрицательной")
    private BigDecimal price;

    @NotBlank(message = "Выберите валюту")
    @Pattern(regexp = "KGS|RUB|USD", message = "Валюта должна быть KGS, RUB или USD")
    private String currency = "KGS";

    @NotNull(message = "Введите срок доступа")
    @Min(value = 1, message = "Срок доступа — минимум 1 день")
    private Integer accessDurationDays;

    private Boolean isPublished = false;

    @Min(value = 0, message = "Порядок не может быть отрицательным")
    private Integer sortOrder = 0;

    private String audience;

    private String problems;

    private String results;

    @Size(max = 255, message = "Формат не длиннее 255 символов")
    private String formatInfo;

    @Size(max = 255, message = "Продолжительность не длиннее 255 символов")
    private String durationInfo;

    private String materialsInfo;

    private String curatorInfo;

    private String certificateRules;
}
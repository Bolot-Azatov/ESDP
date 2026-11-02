package org.test.esdp.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseTranslationForm {

    @Size(max = 255, message = "Название не длиннее 255 символов")
    @Pattern(regexp = "[^<>*_#`\\r\\n]*", message = "Название — обычный текст без форматирования: нельзя использовать < > * _ # ` и переносы строк")
    private String title;

    private String description;
}

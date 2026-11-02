package org.test.esdp.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ItemTranslationForm {

    @Size(max = 255, message = "Название не длиннее 255 символов")
    private String title;

    private String content;

    @Size(max = 255, message = "Ссылка не длиннее 255 символов")
    private String videoUrl;

    @Size(max = 255, message = "Имя файла не длиннее 255 символов")
    private String attachmentUrl;
}

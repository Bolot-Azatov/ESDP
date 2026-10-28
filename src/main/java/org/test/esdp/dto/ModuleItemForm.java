package org.test.esdp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.test.esdp.model.ModuleItem;

@Data
@NoArgsConstructor
public class ModuleItemForm {

    @NotBlank(message = "Введите название элемента")
    @Size(max = 255, message = "Название не длиннее 255 символов")
    private String title;

    @NotNull(message = "Выберите тип элемента")
    private ModuleItem.ItemType itemType;

    @NotNull(message = "Укажите порядковый номер")
    @Min(value = 1, message = "Номер должен быть не меньше 1")
    private Integer orderIndex;

    @Size(max = 255, message = "Ссылка не длиннее 255 символов")
    private String videoUrl;

    private String content;

    @Size(max = 255, message = "Имя файла не длиннее 255 символов")
    private String attachmentUrl;

    private Boolean isMandatory;

    private Boolean isActive;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ModuleForm {

    @NotBlank(message = "Введите название модуля")
    @Size(max = 255, message = "Название не длиннее 255 символов")
    private String title;

    private String goal;

    @NotNull(message = "Укажите порядковый номер")
    @Min(value = 1, message = "Номер должен быть не меньше 1")
    private Integer orderIndex;
}

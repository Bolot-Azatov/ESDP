
package org.test.esdp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.test.esdp.model.Enrollment;

@Data
public class GrantAccessForm {

    @NotBlank(message = "Введите email ученика")
    @Email(message = "Некорректный email")
    private String email;

    @NotNull(message = "Выберите курс")
    private Long courseId;

    @NotNull(message = "Укажите срок доступа")
    @Min(value = 1, message = "Срок должен быть не меньше 1 дня")
    private Integer days;

    @NotNull(message = "Выберите источник доступа")
    private Enrollment.SourceType sourceType;
}

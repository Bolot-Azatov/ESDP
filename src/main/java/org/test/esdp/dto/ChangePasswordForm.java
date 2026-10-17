package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class ChangePasswordForm {

    @NotBlank(message = "Введите текущий пароль")
    private String oldPassword;

    @NotBlank
    @Size(
            min = 8,
            max = 72,
            message = "Пароль должен содержать от 8 до 72 символов"
    )
    private String newPassword;

    @NotBlank(message = "Подтвердите пароль")
    private String confirmPassword;
}

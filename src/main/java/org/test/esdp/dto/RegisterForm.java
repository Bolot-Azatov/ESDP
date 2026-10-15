package org.test.esdp.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterForm {

    @NotBlank(message = "Введите имя")
    @Size(min = 2, max = 100, message = "Имя должно содержать от 2 до 100 символов")
    private String name;

    @NotBlank(message = "Введите фамилию")
    @Size(min = 1, max = 100, message = "Фамилия должна содержать от 1 до 100 символов")
    private String lastName;

    @NotBlank(message = "Введите email")
    @Email(message = "Введите корректный email")
    @Size(max = 100, message = "Email должен быть не длиннее 100 символов")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    private String password;

    @NotBlank(message = "Подтвердите пароль")
    @Size(min = 8, max = 72, message = "Подтверждение пароля должно содержать от 8 до 72 символов")
    private String confirmPassword;

    @AssertTrue(message = "Нам необходимо ваше соглашение на обработку данных")
    private boolean agreement;
}
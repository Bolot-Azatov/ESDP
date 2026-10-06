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
    @Size(min = 1, max = 120)
    private String name;

    @NotBlank(message = "Введите фамилия")
    @Size(min = 1, max = 120)
    private String lastName;

    @NotBlank(message = "Введите корректный email")
    @Email
    private String email;

    @NotBlank(message = "Пароль должен состоять от 8 до 72 символов")
    @Size(min = 8, max = 72)
    private String password;

    @NotBlank(message = "Подтвердите пароль")
    @Size(min = 8, max = 72)
    private String confirmPassword;

    @AssertTrue(message = "Нам необходимо ваше соглашение на обработку данных")
    private boolean agreement;

}

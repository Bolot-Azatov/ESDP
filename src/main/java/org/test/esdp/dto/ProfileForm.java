package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProfileForm {

    @NotBlank(message = "Введите имя")
    @Size(min = 2, max = 100,
            message = "Имя должно содержать от 2 до 100 символов")
    private String name;

    @NotBlank(message = "Введите фамилию")
    @Size(min = 1, max = 100,
            message = "Фамилия должна содержать от 1 до 100 символов")
    private String lastName;

    @Size(max = 30)
    @Pattern(
            regexp = "^[0-9+()\\-\\s]*$",
            message = "Телефон может содержать только цифры, +, скобки и дефис"
    )
    private String phone;
}
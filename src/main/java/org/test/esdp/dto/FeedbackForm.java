package org.test.esdp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FeedbackForm {

    @NotBlank(message = "Введите имя")
    @Size(max = 100)
    private String name;

    @NotBlank
    @Email(message = "Введите корректный email")
    @Size(max = 100)
    private String email;

    @NotBlank(message = "Введите сообщение")
    @Size(max = 5000)
    private String message;

    private String honeypot;

}

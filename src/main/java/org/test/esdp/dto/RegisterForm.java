
package org.test.esdp.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterForm {

    @NotBlank(message = "{auth.register.name.required}")
    @Size(
            min = 2,
            max = 100,
            message = "{auth.register.name.size}"
    )
    private String name;

    @NotBlank(message = "{auth.register.lastName.required}")
    @Size(
            min = 1,
            max = 100,
            message = "{auth.register.lastName.size}"
    )
    private String lastName;

    @NotBlank(message = "{auth.register.email.required}")
    @Email(message = "{auth.register.email.invalid}")
    @Size(
            max = 100,
            message = "{auth.register.email.size}"
    )
    private String email;

    @Size(
            max = 30,
            message = "{auth.register.phone.size}"
    )
    @Pattern(
            regexp = "^[0-9+()\\-\\s]*$",
            message = "{auth.register.phone.pattern}"
    )
    private String phone;

    @NotBlank(message = "{auth.register.password.required}")
    @Size(
            min = 8,
            max = 72,
            message = "{auth.register.password.size}"
    )
    private String password;

    @NotBlank(message = "{auth.register.confirm.required}")
    @Size(
            min = 8,
            max = 72,
            message = "{auth.register.confirm.size}"
    )
    private String confirmPassword;

    @AssertTrue(message = "{auth.register.agreement.required}")
    private boolean agreement;
}

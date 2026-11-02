
package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordForm {

    private String token;

    @NotBlank(message = "{auth.reset.password.required}")
    @Size(
            min = 8,
            max = 72,
            message = "{auth.reset.password.size}"
    )
    private String password;

    @NotBlank(message = "{auth.reset.confirm.required}")
    @Size(
            min = 8,
            max = 72,
            message = "{auth.reset.confirm.size}"
    )
    private String confirmPassword;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class ChangePasswordForm {

    @NotBlank(message = "{cabinet.profile.oldPassword.required}")
    private String oldPassword;

    @NotBlank
    @Size(
            min = 8,
            max = 72,
            message = "{cabinet.profile.newPassword.size}"
    )
    private String newPassword;

    @NotBlank(message = "{cabinet.profile.confirmPassword.required}")
    private String confirmPassword;
}

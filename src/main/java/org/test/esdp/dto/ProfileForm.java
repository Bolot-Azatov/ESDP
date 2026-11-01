package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProfileForm {

    @NotBlank(message = "{cabinet.profile.name.required}")
    @Size(min = 2, max = 100,
            message = "{cabinet.profile.name.size}")
    private String name;

    @NotBlank(message = "{cabinet.profile.lastName.required}")
    @Size(min = 1, max = 100,
            message = "{cabinet.profile.lastName.size}")
    private String lastName;

    @Size(max = 30)
    @Pattern(
            regexp = "^[0-9+()\\-\\s]*$",
            message = "{cabinet.profile.phone.pattern}"
    )
    private String phone;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.test.esdp.model.Enrollment;

@Data
public class GrantAccessForm {

    @NotBlank(message = "{admin.validation.grant.email.required}")
    @Email(message = "{admin.validation.grant.email.invalid}")
    private String email;

    @NotNull(message = "{admin.validation.grant.course.required}")
    private Long courseId;

    @NotNull(message = "{admin.validation.grant.days.required}")
    @Min(value = 1, message = "{admin.validation.grant.days.min}")
    private Integer days;

    @NotNull(message = "{admin.validation.grant.source.required}")
    private Enrollment.SourceType sourceType;

    @Size(max = 150, message = "{admin.validation.grant.company.size}")
    private String companyName;
}

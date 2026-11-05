package org.test.esdp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CorporateRequestForm {

    @NotBlank(message = "{home.corporate.form.company.required}")
    @Size(max = 255, message = "{home.corporate.form.company.size}")
    private String companyName;

    @NotBlank(message = "{home.corporate.form.contact.required}")
    @Size(max = 100, message = "{home.corporate.form.contact.size}")
    private String contactName;

    @NotBlank(message = "{home.corporate.form.email.required}")
    @Email(message = "{home.corporate.form.email.invalid}")
    @Size(max = 100, message = "{home.corporate.form.email.size}")
    private String email;

    @Size(max = 30, message = "{home.corporate.form.phone.size}")
    @Pattern(regexp = "^[0-9+()\\-\\s]*$", message = "{home.corporate.form.phone.pattern}")
    private String phone;

    @Positive(message = "{home.corporate.form.employees.positive}")
    private Integer employeesCount;

    private Long courseId;

    @Size(max = 1000, message = "{home.corporate.form.message.size}")
    private String message;

    private String honeypot;
}
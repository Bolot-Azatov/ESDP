package org.test.esdp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ModuleForm {

    @NotBlank(message = "{admin.validation.module.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    private String goal;

    @NotNull(message = "{admin.validation.orderIndex.required}")
    @Min(value = 1, message = "{admin.validation.orderIndex.min}")
    private Integer orderIndex;
}

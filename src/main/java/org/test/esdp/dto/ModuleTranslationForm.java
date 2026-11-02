package org.test.esdp.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ModuleTranslationForm {

    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    private String goal;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ModuleTranslationForm {

    @Size(max = 255, message = "Название не длиннее 255 символов")
    private String title;

    private String goal;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.test.esdp.validation.VideoUrl;
import lombok.NoArgsConstructor;
import org.test.esdp.model.ModuleItem;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class ModuleItemForm {

    private Long moduleId;

    @NotBlank(message = "{admin.validation.item.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    @NotNull(message = "{admin.validation.item.type.required}")
    private ModuleItem.ItemType itemType;

    @Size(max = 255, message = "{admin.validation.title.size}")
    private String ritualTitle;

    private String ritualInstructions;

    @Min(value = 1, message = "{admin.validation.ritual.frequency.range}")
    @Max(value = 7, message = "{admin.validation.ritual.frequency.range}")
    private Integer ritualFrequencyPerWeek;

    @NotNull(message = "{admin.validation.orderIndex.required}")
    @Min(value = 1, message = "{admin.validation.orderIndex.min}")
    private Integer orderIndex;

    @Size(max = 255, message = "{admin.validation.link.size}")
    @VideoUrl
    private String videoUrl;

    private String content;

    @Size(max = 255, message = "{admin.validation.file.size}")
    private String attachmentUrl;

    private Boolean isMandatory;

    private Boolean isActive;

    private List<DiagnosticQuestionForm> diagnosticQuestions = new ArrayList<>();
}

package org.test.esdp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.test.esdp.model.ModuleItem;

@Data
@NoArgsConstructor
public class ModuleItemForm {

    @NotBlank(message = "{admin.validation.item.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    @NotNull(message = "{admin.validation.item.type.required}")
    private ModuleItem.ItemType itemType;

    @NotNull(message = "{admin.validation.orderIndex.required}")
    @Min(value = 1, message = "{admin.validation.orderIndex.min}")
    private Integer orderIndex;

    @Size(max = 255, message = "{admin.validation.link.size}")
    private String videoUrl;

    private String content;

    @Size(max = 255, message = "{admin.validation.file.size}")
    private String attachmentUrl;

    private Boolean isMandatory;

    private Boolean isActive;
}

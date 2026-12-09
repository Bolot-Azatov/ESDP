package org.test.esdp.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.test.esdp.validation.VideoUrl;

@Data
public class ItemTranslationForm {

    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    private String content;

    @Size(max = 255, message = "{admin.validation.link.size}")
    @VideoUrl
    private String videoUrl;

    @Size(max = 255, message = "{admin.validation.file.size}")
    private String attachmentUrl;
}

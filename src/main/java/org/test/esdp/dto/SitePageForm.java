package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SitePageForm {

    @NotBlank(message = "{admin.validation.page.title.required}")
    @Size(max = 200, message = "{admin.validation.page.title.size}")
    private String title;

    @Size(max = 300, message = "{admin.validation.page.subtitle.size}")
    private String subtitle;

    @Size(max = 2000, message = "{admin.validation.page.summary.size}")
    private String summary;

    @Size(max = 100000, message = "{admin.validation.page.content.size}")
    private String content;

    private String imageUrl;
}

package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.test.esdp.model.Article;

@Data
@NoArgsConstructor
public class ArticleForm {

    @NotBlank(message = "{admin.validation.article.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    @Size(max = 500, message = "{admin.validation.article.summary.size}")
    private String summary;

    @NotBlank(message = "{admin.validation.article.content.required}")
    private String content;

    @Size(max = 255, message = "{admin.validation.cover.size}")
    private String coverUrl;

    private Boolean isPublished = false;

    private Article.Rubric rubric;
}

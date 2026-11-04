package org.test.esdp.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseTranslationForm {

    @Size(max = 255, message = "{admin.validation.title.size}")
    @Pattern(regexp = "[^<>*_#`\\r\\n]*", message = "{admin.validation.title.plain}")
    private String title;

    private String description;

    private String audience;

    private String problems;

    private String results;

    @Size(max = 255, message = "{admin.validation.format.size}")
    private String formatInfo;

    @Size(max = 255, message = "{admin.validation.duration.size}")
    private String durationInfo;

    private String materialsInfo;

    private String curatorInfo;

    private String certificateRules;
}

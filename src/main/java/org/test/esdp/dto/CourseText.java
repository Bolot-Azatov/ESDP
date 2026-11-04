package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CourseText {

    private String title;
    private String description;
    private String audience;
    private String problems;
    private String results;
    private String formatInfo;
    private String durationInfo;
    private String materialsInfo;
    private String curatorInfo;
    private String certificateRules;
}

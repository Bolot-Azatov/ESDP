package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StudentMaterialView {

    private Long itemId;

    private String itemTitle;

    private String courseTitle;

    private String moduleTitle;

    private String fileName;

    private String downloadUrl;
}
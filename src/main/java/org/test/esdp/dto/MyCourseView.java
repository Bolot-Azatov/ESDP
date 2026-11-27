package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@AllArgsConstructor
public class MyCourseView {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private Course course;
    private String title;
    private int percent;
    private LocalDateTime accessEndDate;
    private ModuleItem lastItem;
    private int completedModules;
    private int moduleCount;

    public String getAccessEndDateText() {
        return accessEndDate.format(DATE_FORMAT);
    }
}

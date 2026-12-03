package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Enrollment;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CorporateEmployeeRow {

    private String studentName;
    private String email;
    private String courseTitle;
    private int percent;
    private String lastLessonTitle;
    private LocalDateTime accessEndDate;
    private Enrollment.Status status;
}

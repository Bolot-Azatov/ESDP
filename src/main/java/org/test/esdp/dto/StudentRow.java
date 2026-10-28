package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Enrollment;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class StudentRow {

    private Long enrollmentId;

    private String studentName;

    private String studentEmail;

    private String courseTitle;

    private int percent;

    private String lastItemTitle;

    private LocalDateTime accessEndDate;

    private Enrollment.Status status;
}
package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class EnrollmentAdminView {

    private Long id;
    private String studentName;
    private String email;
    private String courseTitle;
    private Enrollment.SourceType sourceType;
    private LocalDateTime accessStartDate;
    private LocalDateTime accessEndDate;
    private Enrollment.Status status;
    private String curatorName;
    private Long curatorId;

    public static EnrollmentAdminView from(Enrollment enrollment) {

        User student = enrollment.getUser();
        User curator = enrollment.getAssignedCurator();

        String curatorName = curator == null
                ? "Не назначен"
                : curator.getFirstName() + " " + curator.getLastName();


        return new EnrollmentAdminView(
                enrollment.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                enrollment.getCourse().getTitle(),
                enrollment.getSourceType(),
                enrollment.getAccessStartDate(),
                enrollment.getAccessEndDate(),
                enrollment.getStatus(),
                curatorName,
                curator == null ? null : curator.getId()
        );


    }
}
package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PendingCertificateView {

    private Long courseId;
    private String courseTitle;
    private int completedLessons;
    private int requiredLessons;
    private int percent;

    public boolean isLessonsDone() {
        return requiredLessons > 0 && completedLessons >= requiredLessons;
    }
}

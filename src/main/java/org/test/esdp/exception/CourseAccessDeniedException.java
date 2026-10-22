package org.test.esdp.exception;

import lombok.Getter;

@Getter
public class CourseAccessDeniedException extends RuntimeException {

    private final Long courseId;

    public CourseAccessDeniedException(Long courseId) {
        super("Доступ к курсу запрещён");
        this.courseId = courseId;
    }
}
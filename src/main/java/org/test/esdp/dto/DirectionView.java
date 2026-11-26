package org.test.esdp.dto;

import org.test.esdp.model.Course;

import java.util.List;

public record DirectionView(String code, String title, List<Course> courses) {
}

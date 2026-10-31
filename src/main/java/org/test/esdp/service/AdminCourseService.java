package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.CourseForm;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;

import java.util.List;

public interface AdminCourseService {

    Page<Course> getCourses(int page, int size);

    CourseForm toForm(Long courseId);

    Course create(CourseForm form);

    void update(Long courseId, CourseForm form);

    void togglePublish(Long courseId);

    List<Category> getCategories();

    List<String> getCurrencies();
}
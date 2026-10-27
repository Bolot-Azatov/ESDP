package org.test.esdp.service;

import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;

import java.util.List;

public interface CourseService {

    CourseStructure getStructure(Long courseId);

    ModuleItem getItem(Long itemId);

    List<Course> findAllForAdmin();
}

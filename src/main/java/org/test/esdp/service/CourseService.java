package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DirectionView;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;

import java.util.List;

public interface CourseService {

    CourseStructure getStructure(Long courseId);

    ModuleItem getItem(Long itemId);

    ModuleItem getVisibleItem(Long courseId, Long itemId);

    List<Course> findAllForAdmin();

    @Transactional(readOnly = true)
    Course getByIdForAdmin(Long courseId);

    Page<Course> findPublishedPage(int requestedPage);

    Page<Course> findPublishedPageByDirection(int requestedPage, String code);

    List<DirectionView> getDirections();

    List<Course> findPublishedCourses();
}
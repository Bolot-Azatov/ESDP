package org.test.esdp.service;

import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.ModuleItem;

public interface CourseService {

    CourseStructure getStructure(Long courseId);

    ModuleItem getItem(Long itemId);
}

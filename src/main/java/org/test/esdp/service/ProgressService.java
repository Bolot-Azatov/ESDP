package org.test.esdp.service;

import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;

import java.util.Set;

public interface ProgressService {

    void completeItem(Enrollment enrollment, ModuleItem item);

    int getProgressPercent(Enrollment enrollment, CourseStructure structure);

    ModuleItem getLastOpenedItem(Enrollment enrollment, CourseStructure structure);

    void markOpened(Enrollment enrollment, ModuleItem item);

    ModuleItem getNextItem(CourseStructure structure, ModuleItem item);

    @Transactional(readOnly = true)
    Set<Long> getCompletedIds(Long enrollmentId);
}
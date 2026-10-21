package org.test.esdp.service;

import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;

public interface ProgressService {

    void completeItem(Enrollment enrollment, ModuleItem item);

    @Transactional(readOnly = true)
    ModuleItem getLastOpenedItem(
            Enrollment enrollment,
            CourseStructure structure
    );

    @Transactional
    void markOpened(
            Enrollment enrollment,
            ModuleItem item
    );

    @Transactional(readOnly = true)
    ModuleItem getNextItem(CourseStructure structure, ModuleItem item);
}

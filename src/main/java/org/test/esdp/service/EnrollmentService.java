
package org.test.esdp.service;

import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;

import java.util.Optional;

public interface EnrollmentService {

    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

    void markOpened(Enrollment enrollment, ModuleItem item);
}

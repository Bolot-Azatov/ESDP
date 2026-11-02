
package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;

import java.util.List;
import java.util.Optional;

public interface EnrollmentService {

    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

    void markOpened(Enrollment enrollment, ModuleItem item);

    List<EnrollmentAdminView> findForAdmin(Long courseId);

    void grantManual(
            String email,
            Long courseId,
            int days,
            Enrollment.SourceType source
    );

    void toggleBlocked(Long enrollmentId);

    void assignCurator(Long enrollmentId, Long curatorId);

    List<Enrollment> findAllForDashboard();

    Page<EnrollmentAdminView> findForAdmin(
            Long courseId,
            int requestedPage
    );
}

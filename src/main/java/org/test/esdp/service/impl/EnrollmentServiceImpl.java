
package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.EnrollmentService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId) {
        return enrollmentRepository.findByUserIdAndCourseId(userId, courseId);
    }

    @Override
    @Transactional
    public void markOpened(Enrollment enrollment, ModuleItem item) {
        enrollment.setLastOpenedItem(item);
        enrollmentRepository.save(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentAdminView> findForAdmin(Long courseId) {

        List<Enrollment> enrollments;

        if (courseId == null) {
            enrollments = enrollmentRepository.findAllByOrderByCreatedAtDesc();
        } else {
            enrollments = enrollmentRepository
                    .findByCourseIdOrderByCreatedAtDesc(courseId);
        }

        return enrollments.stream()
                .map(EnrollmentAdminView::from)
                .toList();
    }
}

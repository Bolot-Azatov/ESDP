package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.service.CuratorDashboardService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuratorDashboardServiceImpl implements CuratorDashboardService {

    private final CuratorEnrollmentRepository curatorEnrollmentRepository;
    private final PracticeSubmissionRepository practiceSubmissionRepository;

    @Override
    @Transactional(readOnly = true)
    public CuratorDashboardView getDashboard(User user) {
        boolean admin = user.getRole() == User.Role.ADMIN;

        List<Enrollment> enrollments;
        List<PracticeSubmission> waiting;

        if (admin) {
            enrollments = curatorEnrollmentRepository.findAll();
            waiting = practiceSubmissionRepository.findByStatusOrderByCreatedAtAsc(
                    PracticeSubmission.ReviewStatus.SUBMITTED);
        } else {
            enrollments = curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(user.getId());
            waiting = practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                    user.getId(), PracticeSubmission.ReviewStatus.SUBMITTED);
        }

        int studentsCount = countStudents(enrollments);
        return new CuratorDashboardView(studentsCount, waiting.size(), admin);
    }

    private int countStudents(List<Enrollment> enrollments) {
        List<Long> studentIds = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            Long studentId = enrollment.getUser().getId();
            if (!studentIds.contains(studentId)) {
                studentIds.add(studentId);
            }
        }
        return studentIds.size();
    }
}
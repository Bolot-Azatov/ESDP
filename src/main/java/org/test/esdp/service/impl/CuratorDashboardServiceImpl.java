package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.dto.SubmissionRowView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.service.CuratorDashboardService;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuratorDashboardServiceImpl implements CuratorDashboardService {

    private final CuratorEnrollmentRepository curatorEnrollmentRepository;
    private final PracticeSubmissionRepository practiceSubmissionRepository;
    private final SupportThreadRepository supportThreadRepository;

    private static final int LATEST_SIZE = 5;

    @Override
    @Transactional(readOnly = true)
    public CuratorDashboardView getDashboard(User user) {
        boolean admin = user.getRole() == User.Role.ADMIN;

        List<Enrollment> enrollments;
        List<PracticeSubmission> waiting;
        List<SupportThread> latestQuestions;

        if (admin) {
            enrollments = curatorEnrollmentRepository.findAll();
            waiting = practiceSubmissionRepository.findByStatusOrderByCreatedAtAsc(
                    PracticeSubmission.ReviewStatus.SUBMITTED);
            latestQuestions = supportThreadRepository.findTop5ByStatusOrderByUpdatedAtDesc(
                    SupportThread.ThreadStatus.WAITING_CURATOR);
        } else {
            enrollments = curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(user.getId());
            waiting = practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                    user.getId(), PracticeSubmission.ReviewStatus.SUBMITTED);
            latestQuestions = supportThreadRepository.findTop5ByCuratorIdAndStatusOrderByUpdatedAtDesc(
                    user.getId(), SupportThread.ThreadStatus.WAITING_CURATOR);
        }

        List<SubmissionRowView> latestSubmissions = new ArrayList<>();
        for (PracticeSubmission submission : waiting) {
            if (latestSubmissions.size() < LATEST_SIZE) {
                latestSubmissions.add(SubmissionRowView.from(submission));
            }
        }

        int studentsCount = countStudents(enrollments);
        return new CuratorDashboardView(
                studentsCount,
                waiting.size(),
                countWaitingQuestions(user),
                latestSubmissions,
                latestQuestions,
                admin
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long countWaitingSubmissions(User user) {
        if (user.getRole() == User.Role.ADMIN) {
            return practiceSubmissionRepository.countByStatus(PracticeSubmission.ReviewStatus.SUBMITTED);
        }
        return practiceSubmissionRepository.countByEnrollmentAssignedCuratorIdAndStatus(
                user.getId(), PracticeSubmission.ReviewStatus.SUBMITTED);
    }

    @Override
    @Transactional(readOnly = true)
    public long countWaitingQuestions(User user) {
        if (user.getRole() == User.Role.ADMIN) {
            return supportThreadRepository.countByStatus(SupportThread.ThreadStatus.WAITING_CURATOR);
        }
        return supportThreadRepository.countByCuratorIdAndStatus(
                user.getId(), SupportThread.ThreadStatus.WAITING_CURATOR);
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
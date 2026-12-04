package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.dto.SubmissionRowView;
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

    @Override
    @Transactional(readOnly = true)
    public CuratorDashboardView getDashboard(User user) {
        boolean admin = user.getRole() == User.Role.ADMIN;

        long studentsCount;
        List<PracticeSubmission> latest;
        List<SupportThread> latestQuestions;

        if (admin) {
            studentsCount = curatorEnrollmentRepository.countDistinctStudents();
            latest = practiceSubmissionRepository.findTop5ByStatusOrderByCreatedAtAsc(
                    PracticeSubmission.ReviewStatus.SUBMITTED);
            latestQuestions = supportThreadRepository.findTop5ByStatusOrderByUpdatedAtDesc(
                    SupportThread.ThreadStatus.WAITING_CURATOR);
        } else {
            studentsCount = curatorEnrollmentRepository.countDistinctStudentsByCuratorId(user.getId());
            latest = practiceSubmissionRepository.findTop5ByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                    user.getId(), PracticeSubmission.ReviewStatus.SUBMITTED);
            latestQuestions = supportThreadRepository.findTop5ByCuratorIdAndStatusOrderByUpdatedAtDesc(
                    user.getId(), SupportThread.ThreadStatus.WAITING_CURATOR);
        }

        List<SubmissionRowView> latestSubmissions = new ArrayList<>();
        for (PracticeSubmission submission : latest) {
            latestSubmissions.add(SubmissionRowView.from(submission));
        }

        return new CuratorDashboardView(
                (int) studentsCount,
                (int) countWaitingSubmissions(user),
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
}
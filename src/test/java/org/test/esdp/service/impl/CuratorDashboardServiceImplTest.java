package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.SupportThreadRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuratorDashboardServiceImplTest {

    @Mock
    private CuratorEnrollmentRepository curatorEnrollmentRepository;

    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;

    @Mock
    private SupportThreadRepository supportThreadRepository;

    @InjectMocks
    private CuratorDashboardServiceImpl dashboardService;

    @Test
    void getDashboardForCuratorReturnsOnlyAssignedStudentsAndWaitingSubmissions() {
        User curator = user(10L, User.Role.CURATOR);

        User student1 = user(101L, User.Role.STUDENT);
        User student2 = user(102L, User.Role.STUDENT);

        Enrollment e1 = enrollment(1L, student1);
        Enrollment e2 = enrollment(2L, student2);
        Enrollment e3 = enrollment(3L, student1);

        when(curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(10L))
                .thenReturn(List.of(e1, e2, e3));
        when(practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                10L, PracticeSubmission.ReviewStatus.SUBMITTED))
                .thenReturn(List.of(new PracticeSubmission(), new PracticeSubmission()));

        SupportThread question = new SupportThread();
        when(supportThreadRepository.findTop5ByCuratorIdAndStatusOrderByUpdatedAtDesc(
                10L, SupportThread.ThreadStatus.WAITING_CURATOR)).thenReturn(List.of(question));
        when(supportThreadRepository.countByCuratorIdAndStatus(10L, SupportThread.ThreadStatus.WAITING_CURATOR))
                .thenReturn(1L);

        CuratorDashboardView view = dashboardService.getDashboard(curator);

        assertFalse(view.isAdmin());
        assertEquals(2, view.getStudentsCount());
        assertEquals(2, view.getSubmissionsWaitingCount());
        assertEquals(1, view.getQuestionsWaitingCount());
        assertEquals(2, view.getLatestSubmissions().size());
        assertEquals(List.of(question), view.getLatestQuestions());
        verify(curatorEnrollmentRepository).findByAssignedCuratorIdOrderByUpdatedAtDesc(10L);
    }

    @Test
    void getDashboardForAdminReturnsAllPlatformStudentsAndSubmissions() {
        User admin = user(1L, User.Role.ADMIN);

        User student1 = user(101L, User.Role.STUDENT);
        User student2 = user(102L, User.Role.STUDENT);
        User student3 = user(103L, User.Role.STUDENT);

        when(curatorEnrollmentRepository.findAll())
                .thenReturn(List.of(enrollment(1L, student1), enrollment(2L, student2), enrollment(3L, student3)));
        when(practiceSubmissionRepository.findByStatusOrderByCreatedAtAsc(PracticeSubmission.ReviewStatus.SUBMITTED))
                .thenReturn(List.of(new PracticeSubmission(), new PracticeSubmission(), new PracticeSubmission()));

        when(supportThreadRepository.findTop5ByStatusOrderByUpdatedAtDesc(SupportThread.ThreadStatus.WAITING_CURATOR))
                .thenReturn(List.of());
        when(supportThreadRepository.countByStatus(SupportThread.ThreadStatus.WAITING_CURATOR)).thenReturn(4L);

        CuratorDashboardView view = dashboardService.getDashboard(admin);

        assertTrue(view.isAdmin());
        assertEquals(4, view.getQuestionsWaitingCount());
        assertEquals(3, view.getStudentsCount());
        assertEquals(3, view.getSubmissionsWaitingCount());
        verify(curatorEnrollmentRepository).findAll();
        verify(practiceSubmissionRepository).findByStatusOrderByCreatedAtAsc(PracticeSubmission.ReviewStatus.SUBMITTED);
    }

    @Test
    void getDashboardEmptyData() {
        User curator = user(10L, User.Role.CURATOR);

        when(curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(10L))
                .thenReturn(List.of());
        when(practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                10L, PracticeSubmission.ReviewStatus.SUBMITTED))
                .thenReturn(List.of());

        CuratorDashboardView view = dashboardService.getDashboard(curator);

        assertEquals(0, view.getStudentsCount());
        assertEquals(0, view.getSubmissionsWaitingCount());
        assertFalse(view.isAdmin());
    }

    @Test
    void latestSubmissionsKeepOnlyFiveOldest() {
        User curator = user(10L, User.Role.CURATOR);
        List<PracticeSubmission> waiting = new ArrayList<>();
        for (long id = 1; id <= 7; id++) {
            PracticeSubmission submission = new PracticeSubmission();
            submission.setId(id);
            waiting.add(submission);
        }
        when(curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(10L)).thenReturn(List.of());
        when(practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatusOrderByCreatedAtAsc(
                10L, PracticeSubmission.ReviewStatus.SUBMITTED)).thenReturn(waiting);

        CuratorDashboardView view = dashboardService.getDashboard(curator);

        assertEquals(7, view.getSubmissionsWaitingCount());
        assertEquals(5, view.getLatestSubmissions().size());
        assertEquals(1L, view.getLatestSubmissions().get(0).getId());
    }

    @Test
    void countersForCuratorUseOwnStudents() {
        User curator = user(10L, User.Role.CURATOR);
        when(practiceSubmissionRepository.countByEnrollmentAssignedCuratorIdAndStatus(
                10L, PracticeSubmission.ReviewStatus.SUBMITTED)).thenReturn(3L);
        when(supportThreadRepository.countByCuratorIdAndStatus(10L, SupportThread.ThreadStatus.WAITING_CURATOR))
                .thenReturn(2L);

        assertEquals(3, dashboardService.countWaitingSubmissions(curator));
        assertEquals(2, dashboardService.countWaitingQuestions(curator));
    }

    @Test
    void countersForAdminUseWholePlatform() {
        User admin = user(1L, User.Role.ADMIN);
        when(practiceSubmissionRepository.countByStatus(PracticeSubmission.ReviewStatus.SUBMITTED)).thenReturn(9L);
        when(supportThreadRepository.countByStatus(SupportThread.ThreadStatus.WAITING_CURATOR)).thenReturn(6L);

        assertEquals(9, dashboardService.countWaitingSubmissions(admin));
        assertEquals(6, dashboardService.countWaitingQuestions(admin));
    }

    private User user(Long id, User.Role role) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        return u;
    }

    private Enrollment enrollment(Long id, User student) {
        Enrollment e = new Enrollment();
        e.setId(id);
        e.setUser(student);
        return e;
    }
}
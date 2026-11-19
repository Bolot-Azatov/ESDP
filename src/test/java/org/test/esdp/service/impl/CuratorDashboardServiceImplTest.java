package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;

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

        CuratorDashboardView view = dashboardService.getDashboard(curator);

        assertFalse(view.isAdmin());
        assertEquals(2, view.getStudentsCount());
        assertEquals(2, view.getSubmissionsWaitingCount());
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

        CuratorDashboardView view = dashboardService.getDashboard(admin);

        assertTrue(view.isAdmin());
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
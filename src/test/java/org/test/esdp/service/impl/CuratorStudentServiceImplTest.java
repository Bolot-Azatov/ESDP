package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.StudentCardView;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuratorStudentServiceImplTest {

    @Mock
    private CuratorEnrollmentRepository curatorEnrollmentRepository;
    @Mock
    private CourseService courseService;
    @Mock
    private ProgressService progressService;
    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;
    @Mock
    private DiagnosticSubmissionRepository diagnosticSubmissionRepository;

    @InjectMocks
    private CuratorStudentServiceImpl curatorStudentService;

    @Test
    void getStudentsForCuratorPaginatesAndCalculatesProgress() {
        User curator = user(10L, User.Role.CURATOR);
        User student = user(101L, User.Role.STUDENT);
        student.setFirstName("Алексей");
        student.setLastName("Иванов");
        student.setEmail("alex@test.local");

        Course course = new Course();
        course.setId(5L);
        course.setTitle("Тестовый курс");

        ModuleItem lastItem = new ModuleItem();
        lastItem.setTitle("Урок 3: Внимание");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollment.setLastOpenedItem(lastItem);
        enrollment.setAccessEndDate(LocalDateTime.now().plusDays(30));
        enrollment.setStatus(Enrollment.Status.ACTIVE);

        Page<Enrollment> page = new PageImpl<>(List.of(enrollment), PageRequest.of(0, 20), 1);
        when(curatorEnrollmentRepository.findByAssignedCuratorId(eq(10L), any(Pageable.class)))
                .thenReturn(page);

        CourseStructure structure = new CourseStructure(course, Collections.emptyList());
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(45);

        Page<StudentRow> result = curatorStudentService.getStudents(curator, 0, 20);

        assertEquals(1, result.getTotalElements());
        StudentRow row = result.getContent().get(0);
        assertEquals(100L, row.getEnrollmentId());
        assertEquals("Алексей Иванов", row.getStudentName());
        assertEquals("Тестовый курс", row.getCourseTitle());
        assertEquals(45, row.getPercent());
        assertEquals("Урок 3: Внимание", row.getLastItemTitle());
    }

    @Test
    void getStudentsForAdminLoadsAllEnrollments() {
        User admin = user(1L, User.Role.ADMIN);
        when(curatorEnrollmentRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        Page<StudentRow> result = curatorStudentService.getStudents(admin, 0, 20);

        assertNotNull(result);
        verify(curatorEnrollmentRepository).findAll(any(Pageable.class));
        verify(curatorEnrollmentRepository, never()).findByAssignedCuratorId(any(), any());
    }

    @Test
    void getStudentsClampsRequestedPageIfOutOfRange() {
        User curator = user(10L, User.Role.CURATOR);
        Page<Enrollment> emptyOutOfBoundsPage = new PageImpl<>(List.of(), PageRequest.of(5, 10), 15);
        Page<Enrollment> clampedPage = new PageImpl<>(List.of(), PageRequest.of(1, 10), 15);

        when(curatorEnrollmentRepository.findByAssignedCuratorId(eq(10L), eq(PageRequest.of(5, 10, org.springframework.data.domain.Sort.by("updatedAt").descending()))))
                .thenReturn(emptyOutOfBoundsPage);
        when(curatorEnrollmentRepository.findByAssignedCuratorId(eq(10L), eq(PageRequest.of(1, 10, org.springframework.data.domain.Sort.by("updatedAt").descending()))))
                .thenReturn(clampedPage);

        Page<StudentRow> result = curatorStudentService.getStudents(curator, 5, 10);

        assertNotNull(result);
        assertEquals(1, result.getPageable().getPageNumber());
    }

    @Test
    void getStudentCardThrowsNotFoundWhenEnrollmentDoesNotExist() {
        User curator = user(10L, User.Role.CURATOR);
        when(curatorEnrollmentRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> curatorStudentService.getStudentCard(curator, 999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getStudentCardThrowsForbiddenWhenCuratorIsNotAssigned() {
        User curator = user(10L, User.Role.CURATOR);
        User anotherCurator = user(20L, User.Role.CURATOR);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setAssignedCurator(anotherCurator);

        when(curatorEnrollmentRepository.findById(100L)).thenReturn(Optional.of(enrollment));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> curatorStudentService.getStudentCard(curator, 100L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void getStudentCardAllowsAdminToViewAnyStudent() {
        User admin = user(1L, User.Role.ADMIN);
        User student = user(101L, User.Role.STUDENT);
        student.setFirstName("Иван");
        student.setLastName("Петров");

        Course course = new Course();
        course.setId(5L);
        course.setTitle("Курс");

        Enrollment enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollment.setAssignedCurator(null);

        when(curatorEnrollmentRepository.findById(100L)).thenReturn(Optional.of(enrollment));
        CourseStructure structure = new CourseStructure(course, List.of());
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(60);
        when(progressService.getCompletedItemIds(100L)).thenReturn(Set.of(1L, 2L));
        when(practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(100L)).thenReturn(List.of());
        when(diagnosticSubmissionRepository.findHistory(101L, 5L)).thenReturn(List.of());

        StudentCardView card = curatorStudentService.getStudentCard(admin, 100L);

        assertNotNull(card);
        assertEquals("Иван Петров", card.getStudentName());
        assertEquals(60, card.getPercent());
        assertEquals(2, card.getCompletedItemIds().size());
    }

    private User user(Long id, User.Role role) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        return u;
    }
}
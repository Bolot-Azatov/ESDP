package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.SupportTransferService;
import org.test.esdp.service.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserService userService;

    @Mock
    private CourseService courseService;

    @Mock
    private SupportTransferService supportTransferService;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    @Test
    void grantManualWithPurchaseSourceFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.PURCHASE));

        assertEquals("Недопустимый источник доступа", ex.getMessage());
        verifyNoInteractions(userService);
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void grantManualWithNullSourceFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 30, null));

        assertEquals("Недопустимый источник доступа", ex.getMessage());
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void grantManualWithZeroDaysFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 0, Enrollment.SourceType.MANUAL));

        assertEquals("Срок должен быть больше нуля", ex.getMessage());
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void grantManualTrimsAndLowercasesEmail() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        enrollmentService.grantManual("  Student@Test.KG  ", 5L, 30, Enrollment.SourceType.MANUAL);

        verify(userService).getByEmail("student@test.kg");
    }

    @Test
    void grantManualCreatesNewEnrollment() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());
        LocalDateTime before = LocalDateTime.now();

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.GIFT);

        LocalDateTime after = LocalDateTime.now();
        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertEquals(student, saved.getUser());
        assertEquals(course, saved.getCourse());
        assertEquals(Enrollment.Status.ACTIVE, saved.getStatus());
        assertEquals(Enrollment.SourceType.GIFT, saved.getSourceType());
        assertFalse(saved.getAccessEndDate().isBefore(before.plusDays(30)));
        assertFalse(saved.getAccessEndDate().isAfter(after.plusDays(30)));
    }

    @Test
    void grantManualExtendsActiveAccessFromEndDate() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        LocalDateTime oldEnd = LocalDateTime.now().plusDays(10);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, oldEnd);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.MANUAL);

        assertEquals(oldEnd.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void grantManualExtendsExpiredAccessFromToday() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        Enrollment existing = enrollment(Enrollment.Status.EXPIRED, LocalDateTime.now().minusDays(5));
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));
        LocalDateTime before = LocalDateTime.now();

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.MANUAL);

        LocalDateTime after = LocalDateTime.now();
        assertFalse(existing.getAccessEndDate().isBefore(before.plusDays(30)));
        assertFalse(existing.getAccessEndDate().isAfter(after.plusDays(30)));
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void toggleBlockedTurnsActiveIntoBlocked() {
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, LocalDateTime.now().plusDays(10));
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.toggleBlocked(7L);

        assertEquals(Enrollment.Status.BLOCKED, enrollment.getStatus());
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void toggleBlockedTurnsBlockedIntoActive() {
        Enrollment enrollment = enrollment(Enrollment.Status.BLOCKED, LocalDateTime.now().plusDays(10));
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.toggleBlocked(7L);

        assertEquals(Enrollment.Status.ACTIVE, enrollment.getStatus());
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void toggleBlockedForExpiredFails() {
        Enrollment enrollment = enrollment(Enrollment.Status.EXPIRED, LocalDateTime.now().minusDays(1));
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        assertThrows(IllegalStateException.class,
                () -> enrollmentService.toggleBlocked(7L));

        assertEquals(Enrollment.Status.EXPIRED, enrollment.getStatus());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void assignCuratorWithoutCuratorRoleFails() {
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, LocalDateTime.now().plusDays(10));
        User student = user(3L, User.Role.STUDENT);
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));
        when(userService.getById(3L)).thenReturn(student);

        assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.assignCurator(7L, 3L));

        assertNull(enrollment.getAssignedCurator());
        verify(enrollmentRepository, never()).save(any());
        verifyNoInteractions(supportTransferService);
    }

    @Test
    void assignCuratorWithNullRemovesCurator() {
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, LocalDateTime.now().plusDays(10));
        enrollment.setAssignedCurator(user(3L, User.Role.CURATOR));
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.assignCurator(7L, null);

        assertNull(enrollment.getAssignedCurator());
        verify(enrollmentRepository).save(enrollment);
        verify(supportTransferService).transferOpenThreads(enrollment, null);
    }

    @Test
    void assignCuratorSavesCuratorAndTransfersThreads() {
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, LocalDateTime.now().plusDays(10));
        User curator = user(3L, User.Role.CURATOR);
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));
        when(userService.getById(3L)).thenReturn(curator);

        enrollmentService.assignCurator(7L, 3L);

        assertEquals(curator, enrollment.getAssignedCurator());
        verify(enrollmentRepository).save(enrollment);
        verify(supportTransferService).transferOpenThreads(enrollment, curator);
    }

    @Test
    void findForAdminUsesPageSizeTwenty() {
        Page<Enrollment> firstPage = new PageImpl<>(new ArrayList<>(), PageRequest.of(0, 20), 0);
        when(enrollmentRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20))).thenReturn(firstPage);

        Page<EnrollmentAdminView> result = enrollmentService.findForAdmin(null, 0);

        assertEquals(20, result.getSize());
        verify(enrollmentRepository).findAllByOrderByCreatedAtDesc(PageRequest.of(0, 20));
    }

    @Test
    void findForAdminReturnsLastPageWhenPageIsTooBig() {
        List<Enrollment> empty = new ArrayList<>();
        Page<Enrollment> firstPage = new PageImpl<>(empty, PageRequest.of(0, 20), 45);
        Page<Enrollment> lastPage = new PageImpl<>(empty, PageRequest.of(2, 20), 45);
        when(enrollmentRepository.findByCourseIdOrderByCreatedAtDesc(5L, PageRequest.of(0, 20))).thenReturn(firstPage);
        when(enrollmentRepository.findByCourseIdOrderByCreatedAtDesc(5L, PageRequest.of(2, 20))).thenReturn(lastPage);

        Page<EnrollmentAdminView> result = enrollmentService.findForAdmin(5L, 10);

        assertEquals(2, result.getNumber());
        verify(enrollmentRepository).findByCourseIdOrderByCreatedAtDesc(5L, PageRequest.of(2, 20));
    }

    private User user(Long id, User.Role role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setEmail("user" + id + "@test.kg");
        return user;
    }

    private Course course(Long id) {
        Course course = new Course();
        course.setId(id);
        return course;
    }

    private Enrollment enrollment(Enrollment.Status status, LocalDateTime endDate) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(status);
        enrollment.setSourceType(Enrollment.SourceType.MANUAL);
        enrollment.setAccessStartDate(LocalDateTime.now().minusDays(30));
        enrollment.setAccessEndDate(endDate);
        return enrollment;
    }
}
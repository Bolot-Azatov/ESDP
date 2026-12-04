package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private AccessServiceImpl accessService;

    @Test
    void nullUserHasNoAccess() {
        boolean result = accessService.hasAccess(null, 5L);

        assertFalse(result);
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void nullCourseIdHasNoAccess() {
        User student = user(1L, User.Role.STUDENT);

        boolean result = accessService.hasAccess(student, null);

        assertFalse(result);
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void adminAlwaysHasAccess() {
        User admin = user(1L, User.Role.ADMIN);

        boolean result = accessService.hasAccess(admin, 5L);

        assertTrue(result);
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void studentWithoutEnrollmentHasNoAccess() {
        User student = user(1L, User.Role.STUDENT);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        boolean result = accessService.hasAccess(student, 5L);

        assertFalse(result);
    }

    @Test
    void activeEnrollmentWithFutureEndDateHasAccess() {
        User student = user(1L, User.Role.STUDENT);
        Enrollment enrollment = enrollment(5L, Enrollment.Status.ACTIVE, LocalDateTime.now(clock).plusDays(10));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        boolean result = accessService.hasAccess(student, 5L);

        assertTrue(result);
    }

    @Test
    void expiredEnrollmentHasNoAccess() {
        User student = user(1L, User.Role.STUDENT);
        Enrollment enrollment = enrollment(5L, Enrollment.Status.ACTIVE, LocalDateTime.now(clock).minusDays(1));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        boolean result = accessService.hasAccess(student, 5L);

        assertFalse(result);
    }

    @Test
    void blockedEnrollmentHasNoAccess() {
        User student = user(1L, User.Role.STUDENT);
        Enrollment enrollment = enrollment(5L, Enrollment.Status.BLOCKED, LocalDateTime.now(clock).plusDays(10));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        boolean result = accessService.hasAccess(student, 5L);

        assertFalse(result);
    }

    @Test
    void checkAccessThrowsWhenNoAccess() {
        User student = user(1L, User.Role.STUDENT);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        try {
            accessService.checkAccess(student, 5L);
            fail("Ожидалось исключение CourseAccessDeniedException");
        } catch (CourseAccessDeniedException ex) {
            assertEquals(5L, ex.getCourseId());
        }
    }

    @Test
    void checkAccessPassesWhenAccessExists() {
        User student = user(1L, User.Role.STUDENT);
        Enrollment enrollment = enrollment(5L, Enrollment.Status.ACTIVE, LocalDateTime.now(clock).plusDays(10));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(enrollment));

        accessService.checkAccess(student, 5L);
    }

    @Test
    void activeEnrollmentsSkipExpiredAndBlocked() {
        User student = user(1L, User.Role.STUDENT);
        Enrollment active = enrollment(5L, Enrollment.Status.ACTIVE, LocalDateTime.now(clock).plusDays(10));
        Enrollment expired = enrollment(6L, Enrollment.Status.ACTIVE, LocalDateTime.now(clock).minusDays(1));
        Enrollment blocked = enrollment(7L, Enrollment.Status.BLOCKED, LocalDateTime.now(clock).plusDays(10));
        List<Enrollment> all = new ArrayList<>();
        all.add(active);
        all.add(expired);
        all.add(blocked);
        when(enrollmentRepository.findByUserIdOrderByUpdatedAtDesc(1L)).thenReturn(all);

        List<Enrollment> result = accessService.getActiveEnrollments(student);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getCourse().getId());
    }

    @Test
    void activeEnrollmentsForNullUserAreEmpty() {
        List<Enrollment> result = accessService.getActiveEnrollments(null);

        assertTrue(result.isEmpty());
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void accessEndDatesAreReturnedByCourse() {
        User student = user(1L, User.Role.STUDENT);
        LocalDateTime firstEnd = LocalDateTime.now(clock).plusDays(10);
        LocalDateTime secondEnd = LocalDateTime.now(clock).plusDays(30);
        List<Enrollment> all = new ArrayList<>();
        all.add(enrollment(5L, Enrollment.Status.ACTIVE, firstEnd));
        all.add(enrollment(6L, Enrollment.Status.ACTIVE, secondEnd));
        all.add(enrollment(7L, Enrollment.Status.BLOCKED, secondEnd));
        when(enrollmentRepository.findByUserIdOrderByUpdatedAtDesc(1L)).thenReturn(all);

        Map<Long, LocalDateTime> result = accessService.getAccessEndDates(student);

        assertEquals(2, result.size());
        assertEquals(firstEnd, result.get(5L));
        assertEquals(secondEnd, result.get(6L));
        assertFalse(result.containsKey(7L));
    }

    private User user(Long id, User.Role role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setEmail("user" + id + "@test.kg");
        return user;
    }

    private Enrollment enrollment(Long courseId, Enrollment.Status status, LocalDateTime endDate) {
        Course course = new Course();
        course.setId(courseId);
        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStatus(status);
        enrollment.setAccessStartDate(LocalDateTime.now(clock).minusDays(30));
        enrollment.setAccessEndDate(endDate);
        return enrollment;
    }
}
package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.test.esdp.dto.EnrollmentAdminView;
import org.test.esdp.model.Company;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.CompanyService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.SupportTransferService;
import org.test.esdp.service.UserService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Mock
    private CompanyService companyService;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    @Test
    void grantManualWithPurchaseSourceFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.PURCHASE, null));

        assertEquals("Недопустимый источник доступа", ex.getMessage());
        verifyNoInteractions(userService);
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void grantManualWithNullSourceFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 30, null, null));

        assertEquals("Недопустимый источник доступа", ex.getMessage());
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void grantManualWithZeroDaysFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> enrollmentService.grantManual("student@test.kg", 5L, 0, Enrollment.SourceType.MANUAL, null));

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

        enrollmentService.grantManual("  Student@Test.KG  ", 5L, 30, Enrollment.SourceType.MANUAL, null);

        verify(userService).getByEmail("student@test.kg");
    }

    @Test
    void grantManualCreatesNewEnrollment() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());
        LocalDateTime now = LocalDateTime.now(clock);

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.GIFT, null);

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertEquals(student, saved.getUser());
        assertEquals(course, saved.getCourse());
        assertEquals(Enrollment.Status.ACTIVE, saved.getStatus());
        assertEquals(Enrollment.SourceType.GIFT, saved.getSourceType());
        assertEquals(now, saved.getAccessStartDate());
        assertEquals(now.plusDays(30), saved.getAccessEndDate());
    }

    @Test
    void grantManualSavesCompanyForCorporateAccess() {
        User student = user(1L, User.Role.STUDENT);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course(5L));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());
        Company alpha = Company.builder().name("ООО Альфа").build();
        when(companyService.findOrCreate("  ООО Альфа  ")).thenReturn(alpha);

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.CORPORATE, "  ООО Альфа  ");

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        assertEquals(alpha, captor.getValue().getCompany());
        assertEquals(Enrollment.SourceType.CORPORATE, captor.getValue().getSourceType());
    }

    @Test
    void grantManualIgnoresCompanyForGiftAccess() {
        User student = user(1L, User.Role.STUDENT);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course(5L));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.GIFT, "ООО Альфа");

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        assertNull(captor.getValue().getCompany());
        verify(companyService, never()).findOrCreate(any());
    }

    @Test
    void giftOnCorporateEnrollmentDetachesCompany() {
        User student = user(1L, User.Role.STUDENT);
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
        existing.setSourceType(Enrollment.SourceType.CORPORATE);
        existing.setCompany(Company.builder().name("ООО Альфа").build());
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course(5L));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.GIFT, null);

        assertEquals(Enrollment.SourceType.GIFT, existing.getSourceType());
        assertNull(existing.getCompany());
    }

    @Test
    void corporateGrantOnManualEnrollmentSetsSourceAndCompany() {
        User student = user(1L, User.Role.STUDENT);
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
        Company alpha = Company.builder().name("ООО Альфа").build();
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course(5L));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));
        when(companyService.findOrCreate("ООО Альфа")).thenReturn(alpha);

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.CORPORATE, "ООО Альфа");

        assertEquals(Enrollment.SourceType.CORPORATE, existing.getSourceType());
        assertEquals(alpha, existing.getCompany());
    }

    @Test
    void grantManualExtendsActiveAccessFromEndDate() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime oldEnd = now.plusDays(10);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, oldEnd, now);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.MANUAL, null);

        assertEquals(oldEnd.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void grantManualExtendsExpiredAccessFromToday() {
        User student = user(1L, User.Role.STUDENT);
        Course course = course(5L);
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment existing = enrollment(Enrollment.Status.EXPIRED, now.minusDays(5), now);
        when(userService.getByEmail("student@test.kg")).thenReturn(student);
        when(courseService.getByIdForAdmin(5L)).thenReturn(course);
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        enrollmentService.grantManual("student@test.kg", 5L, 30, Enrollment.SourceType.MANUAL, null);

        assertEquals(now.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void toggleBlockedTurnsActiveIntoBlocked() {
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.toggleBlocked(7L);

        assertEquals(Enrollment.Status.BLOCKED, enrollment.getStatus());
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void toggleBlockedTurnsBlockedIntoActive() {
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.BLOCKED, now.plusDays(10), now);
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.toggleBlocked(7L);

        assertEquals(Enrollment.Status.ACTIVE, enrollment.getStatus());
        verify(enrollmentRepository).save(enrollment);
    }

    @Test
    void toggleBlockedForExpiredFails() {
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.EXPIRED, now.minusDays(1), now);
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        assertThrows(IllegalStateException.class,
                () -> enrollmentService.toggleBlocked(7L));

        assertEquals(Enrollment.Status.EXPIRED, enrollment.getStatus());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void assignCuratorWithoutCuratorRoleFails() {
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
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
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
        enrollment.setAssignedCurator(user(3L, User.Role.CURATOR));
        when(enrollmentRepository.findById(7L)).thenReturn(Optional.of(enrollment));

        enrollmentService.assignCurator(7L, null);

        assertNull(enrollment.getAssignedCurator());
        verify(enrollmentRepository).save(enrollment);
        verify(supportTransferService).transferOpenThreads(enrollment, null);
    }

    @Test
    void assignCuratorSavesCuratorAndTransfersThreads() {
        LocalDateTime now = LocalDateTime.now(clock);
        Enrollment enrollment = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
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

    private Enrollment enrollment(Enrollment.Status status, LocalDateTime endDate, LocalDateTime now) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(status);
        enrollment.setSourceType(Enrollment.SourceType.MANUAL);
        enrollment.setAccessStartDate(now.minusDays(30));
        enrollment.setAccessEndDate(endDate);
        return enrollment;
    }
}
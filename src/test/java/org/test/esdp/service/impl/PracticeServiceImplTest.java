package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PracticeServiceImplTest {

    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;
    @Mock
    private AccessService accessService;
    @Mock
    private CourseService courseService;
    @Mock
    private EnrollmentService enrollmentService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MessageSourceAccessor messages;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private PracticeServiceImpl practiceService;

    @BeforeEach
    void setUp() {
        lenient().when(messages.getMessage("curator.submission.alreadyReviewed"))
                .thenReturn("Работа уже проверена");
    }

    @Test
    void foreignPracticeDetailIsForbidden() {
        when(practiceSubmissionRepository.findById(10L)).thenReturn(Optional.of(submissionOf(user(1L))));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> practiceService.getStudentPracticeDetail(10L, user(2L)));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void foreignPracticeCannotBeMarkedAsViewed() {
        PracticeSubmission submission = submissionOf(user(1L));
        submission.setFeedbackViewed(false);
        when(practiceSubmissionRepository.findById(10L)).thenReturn(Optional.of(submission));

        assertThrows(ResponseStatusException.class, () -> practiceService.markFeedbackAsViewed(10L, user(2L)));

        assertFalse(submission.isFeedbackViewed());
        verify(practiceSubmissionRepository, never()).save(any());
    }

    @Test
    void ownPracticeIsMarkedAsViewed() {
        PracticeSubmission submission = submissionOf(user(1L));
        submission.setFeedbackViewed(false);
        when(practiceSubmissionRepository.findById(10L)).thenReturn(Optional.of(submission));

        practiceService.markFeedbackAsViewed(10L, user(1L));

        assertTrue(submission.isFeedbackViewed());
        verify(practiceSubmissionRepository).save(submission);
    }

    @Test
    void reviewSubmittedSubmissionSucceedsAndSetsReviewedAt() {
        User curator = curator(5L);
        PracticeSubmission submission = submissionWithStatus(curator, PracticeSubmission.ReviewStatus.SUBMITTED);
        when(practiceSubmissionRepository.findById(10L)).thenReturn(Optional.of(submission));

        practiceService.review(10L, curator, "APPROVED", "Отличная работа");

        assertEquals(PracticeSubmission.ReviewStatus.APPROVED, submission.getStatus());
        assertEquals("Отличная работа", submission.getCuratorFeedback());
        assertEquals(curator, submission.getReviewedBy());
        assertEquals(LocalDateTime.now(clock), submission.getReviewedAt());
        assertFalse(submission.isFeedbackViewed());
        verify(practiceSubmissionRepository).save(submission);
    }

    @ParameterizedTest
    @EnumSource(value = PracticeSubmission.ReviewStatus.class,
            names = {"APPROVED", "REVISION_NEEDED", "REJECTED"})
    void reviewNonSubmittedSubmissionIsRejected(PracticeSubmission.ReviewStatus status) {
        User curator = curator(5L);
        PracticeSubmission submission = submissionWithStatus(curator, status);
        when(practiceSubmissionRepository.findById(10L)).thenReturn(Optional.of(submission));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> practiceService.review(10L, curator, "REVISION_NEEDED", "Доработать"));

        assertEquals("Работа уже проверена", ex.getMessage());
        assertEquals(status, submission.getStatus());
        verify(practiceSubmissionRepository, never()).save(any());
    }

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("user" + id + "@test.local");
        user.setRole(User.Role.STUDENT);
        return user;
    }

    private static User curator(Long id) {
        User curator = new User();
        curator.setId(id);
        curator.setEmail("curator" + id + "@test.local");
        curator.setRole(User.Role.CURATOR);
        return curator;
    }

    private static PracticeSubmission submissionOf(User owner) {
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(owner);

        PracticeSubmission submission = new PracticeSubmission();
        submission.setId(10L);
        submission.setEnrollment(enrollment);
        return submission;
    }

    private static PracticeSubmission submissionWithStatus(User curator, PracticeSubmission.ReviewStatus status) {
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(user(1L));
        enrollment.setAssignedCurator(curator);

        PracticeSubmission submission = new PracticeSubmission();
        submission.setId(10L);
        submission.setEnrollment(enrollment);
        submission.setStatus(status);
        return submission;
    }
}
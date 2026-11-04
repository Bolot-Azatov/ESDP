package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.PracticeSubmissionRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 128.4: ученик открывает только свои работы, чужая работа — 403
@ExtendWith(MockitoExtension.class)
class PracticeServiceImplTest {

    @Mock
    private PracticeSubmissionRepository practiceSubmissionRepository;

    @InjectMocks
    private PracticeServiceImpl practiceService;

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

    private static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setEmail("user" + id + "@test.local");
        return user;
    }

    private static PracticeSubmission submissionOf(User owner) {
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(owner);

        PracticeSubmission submission = new PracticeSubmission();
        submission.setId(10L);
        submission.setEnrollment(enrollment);
        return submission;
    }
}

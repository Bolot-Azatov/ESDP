package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.PracticeSubmissionDetailView;
import org.test.esdp.dto.PracticeSubmissionView;
import org.test.esdp.dto.StudentPracticeRowView;
import org.test.esdp.dto.StudentPracticeStatsView;
import org.test.esdp.dto.SubmissionRowView;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;

import java.util.Optional;

public interface PracticeService {

    void submit(User user, Long courseId, Long itemId, String answer);

    Optional<PracticeSubmissionView> getLast(Long enrollmentId, Long itemId);

    Page<SubmissionRowView> getSubmissionsForCurator(String email, PracticeSubmission.ReviewStatus status, int page, int size);

    PracticeSubmissionDetailView getSubmissionForCurator(Long id, User curator);

    void review(Long id, User curator, String decision, String feedback);

    Page<StudentPracticeRowView> getStudentPractices(User user, Long courseId, PracticeSubmission.ReviewStatus status, int page, int size);

    StudentPracticeRowView getStudentPracticeDetail(Long submissionId, User user);

    void markFeedbackAsViewed(Long submissionId, User user);

    long countUnviewedFeedback(User user);

    StudentPracticeStatsView getStudentStats(User user, Long courseId);

}
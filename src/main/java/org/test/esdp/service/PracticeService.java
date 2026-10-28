package org.test.esdp.service;

import org.test.esdp.dto.PracticeSubmissionDetailView;
import org.test.esdp.dto.PracticeSubmissionView;
import org.test.esdp.dto.SubmissionRowView;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;

import java.util.List;
import java.util.Optional;

public interface PracticeService {

    void submit(User user, Long courseId, Long itemId, String answer);

    Optional<PracticeSubmissionView> getLast(Long enrollmentId, Long itemId);

    List<SubmissionRowView> getSubmissionsForCurator(String email, PracticeSubmission.ReviewStatus status);

    PracticeSubmissionDetailView getSubmissionForCurator(Long id, User curator);

    void review(Long id, User curator, String decision, String feedback);

}
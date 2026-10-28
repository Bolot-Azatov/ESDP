package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.PracticeSubmission;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SubmissionRow {

    private Long id;

    private String itemTitle;

    private LocalDateTime createdAt;

    private PracticeSubmission.ReviewStatus status;
}
package org.test.esdp.dto;

import lombok.Builder;
import lombok.Getter;

// Цифры для карточек над списком «Мои практики» (128.6)
@Getter
@Builder
public class StudentPracticeStatsView {

    private long totalCount;
    private long submittedCount;
    private long revisionNeededCount;
    private long approvedCount;
}

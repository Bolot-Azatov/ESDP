package org.test.esdp.service;

import org.test.esdp.dto.ProgressSummary;
import org.test.esdp.model.User;

public interface ProgressSummaryService {

    ProgressSummary build(User user, Long courseId);
}

package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.model.FeedbackMessage;

import java.util.List;

public interface FeedbackService {

    void save(FeedbackForm feedbackForm);

    Page<FeedbackMessage> findPage(int page, int size);

    List<FeedbackMessage> findAllForDashboard();
}

package org.test.esdp.service;

import org.test.esdp.dto.FeedbackForm;
import org.test.esdp.model.FeedbackMessage;

import java.util.List;

public interface FeedbackService {

    void save(FeedbackForm feedbackForm);

    List<FeedbackMessage> findAll();

    List<FeedbackMessage> findAllForDashboard();
}

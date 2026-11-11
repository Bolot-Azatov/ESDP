package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.StateComparisonView;
import org.test.esdp.dto.StateForm;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.User;

import java.time.LocalDate;
import java.util.Optional;

public interface StateService {

    Optional<StateAssessment> getToday(User user);

    void saveToday(User user, StateForm form);

    Page<StateAssessment> getHistory(User user, int page, int size);

    StateComparisonView getWeekComparison(User user);

    Double getAverageScore(User user, LocalDate from, LocalDate to);
}
package org.test.esdp.service;

import org.test.esdp.dto.StateForm;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.User;

import java.util.Optional;

public interface StateService {

    Optional<StateAssessment> getToday(User user);

    void saveToday(User user, StateForm form);
}
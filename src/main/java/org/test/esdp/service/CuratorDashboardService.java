package org.test.esdp.service;

import org.test.esdp.dto.CuratorDashboardView;
import org.test.esdp.model.User;

public interface CuratorDashboardService {

    CuratorDashboardView getDashboard(User user);

    long countWaitingSubmissions(User user);

    long countWaitingQuestions(User user);
}
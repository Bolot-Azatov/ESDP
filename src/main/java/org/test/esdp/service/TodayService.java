package org.test.esdp.service;

import org.test.esdp.dto.TodayTaskView;
import org.test.esdp.model.User;

import java.util.List;

public interface TodayService {

    List<TodayTaskView> getTasks(User user);
}
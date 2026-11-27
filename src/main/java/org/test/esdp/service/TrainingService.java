package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;

import java.util.Optional;
import java.util.List;

public interface TrainingService {

    void saveResult(User user, Long courseId, Long itemId, int timeMs, int mistakes);

    Optional<NeuroTrainingLog> getLastResult(User user, Long itemId);

    Optional<NeuroTrainingLog> getBestResult(User user, Long itemId);

    Page<NeuroTrainingLog> getHistory(User user, int page, int size);

    Optional<NeuroTrainingLog> getBestOverall(User user);

    List<NeuroTrainingLog> getLastAttempts(User user);

    Optional<ModuleItem> findFirstTrainingItem(User user);

}
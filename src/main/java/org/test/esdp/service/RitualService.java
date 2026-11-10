package org.test.esdp.service;

import org.test.esdp.model.NeuroRitual;
import org.test.esdp.model.User;

import java.util.Optional;

public interface RitualService {

    Optional<NeuroRitual> findByModuleItemId(Long itemId);

    NeuroRitual getById(Long ritualId);

    boolean isDoneToday(User user, Long ritualId);

    void markDone(User user, Long ritualId);
}
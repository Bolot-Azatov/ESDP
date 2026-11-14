package org.test.esdp.service;

import org.test.esdp.model.User;

public interface VideoPositionService {

    int getPosition(User user, Long itemId);

    void savePosition(User user, Long courseId, Long itemId, int seconds);
}
package org.test.esdp.service;

import org.test.esdp.model.User;

public interface UserSessionService {

    void expireAllSessions(User user);

    void expireOtherSessions(User user, String currentSessionId);
}
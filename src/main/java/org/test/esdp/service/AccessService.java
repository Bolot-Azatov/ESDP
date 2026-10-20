package org.test.esdp.service;

import org.test.esdp.model.User;

public interface AccessService {
    void checkAccess(User user, Long courseId);
}
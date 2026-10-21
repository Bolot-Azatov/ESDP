package org.test.esdp.service;

import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;

import java.util.List;

public interface AccessService {
    void checkAccess(User user, Long courseId);

    boolean hasAccess(User user, Long courseId);

    List<Enrollment> getActiveEnrollments(User user);
}
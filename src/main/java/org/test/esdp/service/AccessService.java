package org.test.esdp.service;

import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AccessService {
    void checkAccess(User user, Long courseId);

    boolean hasAccess(User user, Long courseId);

    List<Enrollment> getActiveEnrollments(User user);

    Map<Long, LocalDateTime> getAccessEndDates(User user);
}
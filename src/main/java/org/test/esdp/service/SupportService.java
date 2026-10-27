package org.test.esdp.service;

import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;

public interface SupportService {

    SupportThread createThread(User student, Long courseId, Long itemId, String text);

    void reply(Long threadId, User sender, String text);

    void close(Long threadId, User user);

    SupportThread getForUser(Long threadId, User user);
}
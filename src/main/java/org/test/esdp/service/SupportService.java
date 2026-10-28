package org.test.esdp.service;

import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;

import java.util.List;

public interface SupportService {

    SupportThread createThread(User student, Long courseId, Long itemId, String text);

    void reply(Long threadId, User sender, String text);

    void close(Long threadId, User user);

    SupportThread getForUser(Long threadId, User user);

    List<SupportThread> getStudentThreads(User student);

    List<SupportThread> getCuratorThreads(User user);
}

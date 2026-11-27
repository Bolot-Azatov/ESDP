package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.User;

public interface SupportService {

    SupportThread createThread(User student, Long courseId, Long itemId, String text);

    void reply(Long threadId, User sender, String text);

    void close(Long threadId, User user);

    SupportThread getForUser(Long threadId, User user);

    Page<SupportThread> getStudentThreads(User student, int page, int size);

    Page<SupportThread> getCuratorThreads(User user, int page, int size);

    Page<SupportThread> getCuratorThreads(User user, SupportThread.ThreadStatus status, int page, int size);
    long countAnswered(User student);
}

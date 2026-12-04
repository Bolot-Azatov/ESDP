package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.ThreadMessage;
import org.test.esdp.model.User;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.repository.ThreadMessageRepository;
import org.test.esdp.service.NotificationService;
import org.test.esdp.service.SupportTransferService;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupportTransferServiceImpl implements SupportTransferService {

    private final SupportThreadRepository supportThreadRepository;
    private final ThreadMessageRepository threadMessageRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public int transferOpenThreads(Enrollment enrollment, User newCurator) {
        List<SupportThread> threads = supportThreadRepository.findNotClosedByStudentAndCourse(
                enrollment.getUser().getId(),
                enrollment.getCourse().getId(),
                SupportThread.ThreadStatus.CLOSED
        );

        int transferred = 0;
        for (SupportThread thread : threads) {
            if (sameUser(thread.getCurator(), newCurator)) {
                continue;
            }

            thread.setCurator(newCurator);
            supportThreadRepository.save(thread);

            if (newCurator != null) {
                ThreadMessage note = ThreadMessage.builder()
                        .thread(thread)
                        .sender(newCurator)
                        .message("Вопрос передан куратору " + newCurator.getFirstName() + " " + newCurator.getLastName())
                        .build();
                threadMessageRepository.save(note);
                notificationService.notifyUser(newCurator, "telegram.notify.question.transferred",
                        "/curator/questions/" + thread.getId());
            }
            transferred++;
        }

        if (transferred > 0) {
            log.info("Передано вопросов: {} (доступ {}, новый куратор {})", transferred, enrollment.getId(),
                    newCurator != null ? newCurator.getId() : null);
        }
        return transferred;
    }

    private boolean sameUser(User first, User second) {
        if (first == null || second == null) {
            return first == second;
        }
        return Objects.equals(first.getId(), second.getId());
    }
}

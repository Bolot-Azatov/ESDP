package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.SupportThread;
import org.test.esdp.model.ThreadMessage;
import org.test.esdp.model.User;
import org.test.esdp.repository.SupportThreadRepository;
import org.test.esdp.repository.ThreadMessageRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.NotificationService;
import org.test.esdp.service.SupportService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntFunction;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportServiceImpl implements SupportService {

    private final SupportThreadRepository supportThreadRepository;
    private final ThreadMessageRepository threadMessageRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final NotificationService notificationService;
    private final Clock clock;

    @Override
    @Transactional
    public SupportThread createThread(User student, Long courseId, Long itemId, String text) {
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        accessService.checkAccess(student, courseId);

        ModuleItem item = courseService.getVisibleItem(courseId, itemId);

        String cleanText = clean(text);

        User curator = null;
        Optional<Enrollment> enrollmentOpt = enrollmentService.findByUserIdAndCourseId(student.getId(), courseId);
        if (enrollmentOpt.isPresent()) {
            curator = enrollmentOpt.get().getAssignedCurator();
        }

        SupportThread thread = SupportThread.builder()
                .student(student)
                .curator(curator)
                .moduleItem(item)
                .subject(item.getTitle())
                .status(SupportThread.ThreadStatus.WAITING_CURATOR)
                .build();
        supportThreadRepository.save(thread);

        saveMessage(thread, student, cleanText);
        notifyCurator(thread, "telegram.notify.question.new");

        log.info("Создан вопрос {} от пользователя {} по уроку {}", thread.getId(), student.getEmail(), itemId);
        return thread;
    }

    @Override
    @Transactional
    public void reply(Long threadId, User sender, String text) {
        SupportThread thread = getForUser(threadId, sender);

        if (thread.getStatus() == SupportThread.ThreadStatus.CLOSED) {
            // Контроллер покажет это сообщение над формой, а не страницу ошибки 400
            throw new IllegalArgumentException("Вопрос закрыт, писать в него нельзя");
        }

        String cleanText = clean(text);
        saveMessage(thread, sender, cleanText);

        boolean fromStudent = Objects.equals(thread.getStudent().getId(), sender.getId());
        if (fromStudent) {
            thread.setStatus(SupportThread.ThreadStatus.WAITING_CURATOR);
        } else {
            thread.setStatus(SupportThread.ThreadStatus.ANSWERED);
        }
        thread.setUpdatedAt(LocalDateTime.now(clock));
        supportThreadRepository.save(thread);

        if (fromStudent) {
            notifyCurator(thread, "telegram.notify.question.studentReply");
        } else {
            notificationService.notifyUser(thread.getStudent(), "telegram.notify.question.curatorReply",
                    "/cabinet/messages/" + thread.getId());
        }

        log.info("Новое сообщение в вопросе {} от {}", threadId, sender.getEmail());
    }

    @Override
    @Transactional
    public void close(Long threadId, User user) {
        SupportThread thread = getForUser(threadId, user);

        if (thread.getStatus() == SupportThread.ThreadStatus.CLOSED) {
            return;
        }

        thread.setStatus(SupportThread.ThreadStatus.CLOSED);
        supportThreadRepository.save(thread);

        log.info("Вопрос {} закрыт пользователем {}", threadId, user.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public SupportThread getForUser(Long threadId, User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        SupportThread thread = supportThreadRepository.findById(threadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос не найден"));

        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        boolean isStudent = Objects.equals(thread.getStudent().getId(), user.getId());
        boolean isCurator = thread.getCurator() != null
                && Objects.equals(thread.getCurator().getId(), user.getId());

        if (!isAdmin && !isStudent && !isCurator) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этому вопросу");
        }

        return thread;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupportThread> getStudentThreads(User student, int page, int size) {
        if (student == null) {
            return Page.empty();
        }
        return loadClamped(p -> supportThreadRepository.findByStudentIdOrderByUpdatedAtDescIdDesc(
                student.getId(), PageRequest.of(p, size)), page);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAnswered(User student) {
        if (student == null) {
            return 0;
        }
        return supportThreadRepository.countByStudentIdAndStatus(student.getId(), SupportThread.ThreadStatus.ANSWERED);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupportThread> getCuratorThreads(User user, int page, int size) {
        if (user == null) {
            return Page.empty();
        }
        SupportThread.ThreadStatus first = SupportThread.ThreadStatus.WAITING_CURATOR;
        if (user.getRole() == User.Role.ADMIN) {
            return loadClamped(p -> supportThreadRepository.findAllPage(first, PageRequest.of(p, size)), page);
        }
        return loadClamped(p -> supportThreadRepository.findCuratorPage(
                user.getId(), first, PageRequest.of(p, size)), page);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupportThread> getCuratorThreads(User user, SupportThread.ThreadStatus status, int page, int size) {
        if (status == null) {
            return getCuratorThreads(user, page, size);
        }
        if (user == null) {
            return Page.empty();
        }
        int safePage = Math.max(page, 0);
        Page<SupportThread> result = loadByStatus(user, status, safePage, size);
        if (result.getTotalPages() > 0 && result.getNumber() >= result.getTotalPages()) {
            result = loadByStatus(user, status, result.getTotalPages() - 1, size);
        }
        return result;
    }

    private Page<SupportThread> loadByStatus(User user, SupportThread.ThreadStatus status, int page, int size) {
        if (user.getRole() == User.Role.ADMIN) {
            return supportThreadRepository.findByStatusOrderByUpdatedAtDescIdDesc(status, PageRequest.of(page, size));
        }
        return supportThreadRepository.findByCuratorIdAndStatusOrderByUpdatedAtDescIdDesc(
                user.getId(), status, PageRequest.of(page, size));
    }

    private Page<SupportThread> loadClamped(IntFunction<Page<SupportThread>> loader, int page) {
        Page<SupportThread> result = loader.apply(Math.max(page, 0));
        if (result.getTotalPages() > 0 && result.getNumber() >= result.getTotalPages()) {
            result = loader.apply(result.getTotalPages() - 1);
        }
        return result;
    }

    private void notifyCurator(SupportThread thread, String messageKey) {
        String path = "/curator/questions/" + thread.getId();
        if (thread.getCurator() != null) {
            notificationService.notifyUser(thread.getCurator(), messageKey, path);
        } else {
            notificationService.notifyAdmins(messageKey, path);
        }
    }

    private void saveMessage(SupportThread thread, User sender, String text) {
        ThreadMessage message = ThreadMessage.builder()
                .thread(thread)
                .sender(sender)
                .message(text)
                .build();
        threadMessageRepository.save(message);
        thread.getMessages().add(message);
    }

    private String clean(String text) {
        String cleanText = text != null ? text.trim() : "";
        if (cleanText.isBlank()) {
            throw new IllegalArgumentException("Сообщение не может быть пустым");
        }
        return cleanText;
    }
}
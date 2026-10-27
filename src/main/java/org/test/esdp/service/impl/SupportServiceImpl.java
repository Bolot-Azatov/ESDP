package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.test.esdp.service.SupportService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportServiceImpl implements SupportService {

    private final SupportThreadRepository supportThreadRepository;
    private final ThreadMessageRepository threadMessageRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @Override
    @Transactional
    public SupportThread createThread(User student, Long courseId, Long itemId, String text) {
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        accessService.checkAccess(student, courseId);

        ModuleItem item = courseService.getItem(itemId);
        if (!Objects.equals(item.getModule().getCourse().getId(), courseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Урок не найден в этом курсе");
        }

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

        log.info("Создан вопрос {} от пользователя {} по уроку {}", thread.getId(), student.getEmail(), itemId);
        return thread;
    }

    @Override
    @Transactional
    public void reply(Long threadId, User sender, String text) {
        SupportThread thread = getForUser(threadId, sender);

        if (thread.getStatus() == SupportThread.ThreadStatus.CLOSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Вопрос закрыт, писать в него нельзя");
        }

        String cleanText = clean(text);
        saveMessage(thread, sender, cleanText);

        if (Objects.equals(thread.getStudent().getId(), sender.getId())) {
            thread.setStatus(SupportThread.ThreadStatus.WAITING_CURATOR);
        } else {
            thread.setStatus(SupportThread.ThreadStatus.ANSWERED);
        }
        thread.setUpdatedAt(LocalDateTime.now());
        supportThreadRepository.save(thread);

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
    public List<SupportThread> getStudentThreads(User student) {
        if (student == null) {
            return List.of();
        }
        return supportThreadRepository.findByStudentIdOrderByUpdatedAtDesc(student.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportThread> getCuratorThreads(User user) {
        if (user == null) {
            return List.of();
        }

        List<SupportThread> threads;
        if (user.getRole() == User.Role.ADMIN) {
            threads = new ArrayList<>(supportThreadRepository.findAllByOrderByUpdatedAtDesc());
        } else {
            threads = new ArrayList<>(supportThreadRepository.findByCuratorIdOrderByUpdatedAtDesc(user.getId()));
        }

        // Сначала вопросы, которые ждут ответа; внутри групп порядок по дате сохраняется
        threads.sort(Comparator.comparing(
                thread -> thread.getStatus() != SupportThread.ThreadStatus.WAITING_CURATOR));
        return threads;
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

package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.PracticeSubmissionDetailView;
import org.test.esdp.dto.PracticeSubmissionView;
import org.test.esdp.dto.StudentPracticeRowView;
import org.test.esdp.dto.StudentPracticeStatsView;
import org.test.esdp.dto.SubmissionRowView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.NotificationService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.PracticeService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PracticeServiceImpl implements PracticeService {

    private final PracticeSubmissionRepository practiceSubmissionRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final UserRepository userRepository;
    private final Clock clock;
    private final MessageSourceAccessor messages;
    private final NotificationService notificationService;
    private final ProgressService progressService;

    @Override
    @Transactional
    public void submit(User user, Long courseId, Long itemId, String answer) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        ModuleItem item = courseService.getVisibleItem(courseId, itemId);

        if (item.getItemType() != ModuleItem.ItemType.PRACTICE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Элемент не является практическим заданием данного курса");
        }

        String cleanAnswer = answer != null ? answer.trim() : "";
        if (cleanAnswer.isBlank()) {
            throw new IllegalArgumentException("Ответ на практическое задание не может быть пустым");
        }

        Optional<PracticeSubmission> lastSubmissionOpt = practiceSubmissionRepository
                .findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDesc(enrollment.getId(), itemId);

        if (lastSubmissionOpt.isEmpty()) {
            PracticeSubmission newSubmission = PracticeSubmission.builder()
                    .enrollment(enrollment)
                    .moduleItem(item)
                    .studentAnswer(cleanAnswer)
                    .status(PracticeSubmission.ReviewStatus.SUBMITTED)
                    .build();

            practiceSubmissionRepository.save(newSubmission);
            notifyCurator(enrollment, newSubmission);
            log.info("Создан новый ответ на практику {} пользователем {}", itemId, user.getId());
            return;
        }

        PracticeSubmission existingSubmission = lastSubmissionOpt.get();

        if (existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.APPROVED) {
            log.info("Практика {} уже зачтена для пользователя {}, повторное сохранение пропущено", itemId, user.getId());
            return;
        }

        if (existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.SUBMITTED
                || existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
            existingSubmission.setStudentAnswer(cleanAnswer);
            existingSubmission.setStatus(PracticeSubmission.ReviewStatus.SUBMITTED);
            practiceSubmissionRepository.save(existingSubmission);
            notifyCurator(enrollment, existingSubmission);
            log.info("Обновлен ответ на практику {} пользователем {} (статус SUBMITTED)", itemId, user.getId());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PracticeSubmissionView> getLast(Long enrollmentId, Long itemId) {
        if (enrollmentId == null || itemId == null) {
            return Optional.empty();
        }
        return practiceSubmissionRepository
                .findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDesc(enrollmentId, itemId)
                .map(PracticeSubmissionView::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SubmissionRowView> getSubmissionsForCurator(String email, PracticeSubmission.ReviewStatus status, int page, int size) {
        if (email == null || email.isBlank()) {
            return Page.empty();
        }

        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        PracticeSubmission.ReviewStatus targetStatus = status;
        if (targetStatus == null) {
            targetStatus = PracticeSubmission.ReviewStatus.SUBMITTED;
        }

        if (page < 0) {
            page = 0;
        }

        Page<PracticeSubmission> submissions = loadSubmissions(user, targetStatus, page, size);

        if (submissions.getTotalPages() > 0 && page >= submissions.getTotalPages()) {
            page = submissions.getTotalPages() - 1;
            submissions = loadSubmissions(user, targetStatus, page, size);
        }

        List<SubmissionRowView> rows = new ArrayList<>();
        for (PracticeSubmission submission : submissions.getContent()) {
            rows.add(SubmissionRowView.from(submission));
        }

        return new PageImpl<>(rows, submissions.getPageable(), submissions.getTotalElements());
    }

    private Page<PracticeSubmission> loadSubmissions(User user, PracticeSubmission.ReviewStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());

        if (user.getRole() == User.Role.ADMIN) {
            return practiceSubmissionRepository.findByStatus(status, pageable);
        }

        return practiceSubmissionRepository.findByEnrollmentAssignedCuratorIdAndStatus(user.getId(), status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public PracticeSubmissionDetailView getSubmissionForCurator(Long id, User curator) {
        if (curator == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        PracticeSubmission submission = findSubmissionAndCheckCuratorAccess(id, curator);
        return PracticeSubmissionDetailView.from(submission);
    }

    @Override
    @Transactional
    public void review(Long id, User curator, String decision, String feedback) {
        if (curator == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        PracticeSubmission submission = findSubmissionAndCheckCuratorAccess(id, curator);

        if (submission.getStatus() != PracticeSubmission.ReviewStatus.SUBMITTED) {
            throw new IllegalArgumentException(messages.getMessage("curator.submission.alreadyReviewed"));
        }

        PracticeSubmission.ReviewStatus newStatus;
        try {
            newStatus = PracticeSubmission.ReviewStatus.valueOf(decision);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Некорректное решение по проверке задания");
        }

        if (newStatus != PracticeSubmission.ReviewStatus.APPROVED
                && newStatus != PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
            throw new IllegalArgumentException("Решение может быть только 'Принято' или 'На доработку'");
        }

        String cleanFeedback = (feedback != null) ? feedback.trim() : "";

        if (newStatus == PracticeSubmission.ReviewStatus.REVISION_NEEDED && cleanFeedback.isBlank()) {
            throw new IllegalArgumentException("Для отправки задания на доработку комментарий куратора обязателен");
        }

        submission.setStatus(newStatus);
        submission.setCuratorFeedback(cleanFeedback.isBlank() ? null : cleanFeedback);
        submission.setReviewedBy(curator);
        submission.setReviewedAt(LocalDateTime.now(clock));
        // У ученика в меню появится отметка о новой рецензии (128.5)
        submission.setFeedbackViewed(false);

        practiceSubmissionRepository.save(submission);
        log.info("Куратор {} проверил задание {} со статусом {}", curator.getId(), id, newStatus);

        if (newStatus == PracticeSubmission.ReviewStatus.APPROVED && submission.getEnrollment() != null) {
            progressService.completeItem(submission.getEnrollment(), submission.getModuleItem());
        }

        if (submission.getEnrollment() != null) {
            String messageKey = newStatus == PracticeSubmission.ReviewStatus.APPROVED
                    ? "telegram.notify.practice.approved"
                    : "telegram.notify.practice.revision";
            notificationService.notifyUser(submission.getEnrollment().getUser(), messageKey, "/cabinet/practices");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentPracticeRowView> getStudentPractices(User user, Long courseId,
                                                            PracticeSubmission.ReviewStatus status,
                                                            int page, int size) {
        if (user == null || !hasCourseAccess(user, courseId)) {
            return Page.empty();
        }

        Page<PracticeSubmission> submissions = loadStudentPractices(user, courseId, status, Math.max(page, 0), size);
        if (submissions.getTotalPages() > 0 && submissions.getNumber() >= submissions.getTotalPages()) {
            submissions = loadStudentPractices(user, courseId, status, submissions.getTotalPages() - 1, size);
        }
        return submissions.map(StudentPracticeRowView::from);
    }

    private Page<PracticeSubmission> loadStudentPractices(User user, Long courseId,
                                                          PracticeSubmission.ReviewStatus status,
                                                          int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending()));
        return practiceSubmissionRepository.findStudentPractices(user.getId(), courseId, status, pageable);
    }

    private boolean hasCourseAccess(User user, Long courseId) {
        if (courseId == null) {
            return true;
        }
        return accessService.getActiveEnrollments(user).stream()
                .anyMatch(e -> Objects.equals(e.getCourse().getId(), courseId));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentPracticeRowView getStudentPracticeDetail(Long submissionId, User user) {
        return StudentPracticeRowView.from(findOwnSubmission(submissionId, user));
    }

    @Override
    @Transactional
    public void markFeedbackAsViewed(Long submissionId, User user) {
        PracticeSubmission submission = findOwnSubmission(submissionId, user);
        if (!submission.isFeedbackViewed()) {
            submission.setFeedbackViewed(true);
            practiceSubmissionRepository.save(submission);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnviewedFeedback(User user) {
        if (user == null) {
            return 0;
        }
        return practiceSubmissionRepository.countByEnrollmentUserIdAndFeedbackViewedFalse(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentPracticeStatsView getStudentStats(User user, Long courseId) {
        long submitted = 0;
        long revision = 0;
        long approved = 0;
        long total = 0;

        if (user != null && hasCourseAccess(user, courseId)) {
            for (Object[] row : practiceSubmissionRepository.countStudentPracticesByStatus(user.getId(), courseId)) {
                PracticeSubmission.ReviewStatus status = (PracticeSubmission.ReviewStatus) row[0];
                long count = ((Number) row[1]).longValue();
                total += count;
                if (status == PracticeSubmission.ReviewStatus.SUBMITTED) {
                    submitted = count;
                } else if (status == PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
                    revision = count;
                } else if (status == PracticeSubmission.ReviewStatus.APPROVED) {
                    approved = count;
                }
            }
        }

        return StudentPracticeStatsView.builder()
                .totalCount(total)
                .submittedCount(submitted)
                .revisionNeededCount(revision)
                .approvedCount(approved)
                .build();
    }

    private PracticeSubmission findOwnSubmission(Long submissionId, User user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        PracticeSubmission submission = practiceSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено"));

        User owner = submission.getEnrollment().getUser();
        if (!Objects.equals(owner.getId(), user.getId())) {
            log.warn("Отказ в доступе: пользователь {} попытался открыть чужую практику {}", user.getId(), submissionId);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваша работа");
        }
        return submission;
    }

    private void notifyCurator(Enrollment enrollment, PracticeSubmission submission) {
        String path = "/curator/submissions/" + submission.getId();
        if (enrollment.getAssignedCurator() != null) {
            notificationService.notifyUser(enrollment.getAssignedCurator(), "telegram.notify.practice.submitted", path);
        } else {
            notificationService.notifyAdmins("telegram.notify.practice.submitted", path);
        }
    }

    private PracticeSubmission findSubmissionAndCheckCuratorAccess(Long id, User curator) {
        PracticeSubmission submission = practiceSubmissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено"));

        boolean isAdmin = curator.getRole() == User.Role.ADMIN;
        boolean isAssignedCurator = submission.getEnrollment() != null
                && submission.getEnrollment().getAssignedCurator() != null
                && Objects.equals(submission.getEnrollment().getAssignedCurator().getId(), curator.getId());

        if (!isAdmin && !isAssignedCurator) {
            log.warn("Отказ в доступе: пользователь {} попытался проверить чужое задание {}", curator.getId(), id);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет прав для проверки этого задания");
        }

        return submission;
    }

}
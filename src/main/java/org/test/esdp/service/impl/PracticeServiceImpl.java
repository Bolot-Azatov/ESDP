package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.test.esdp.service.PracticeService;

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

    @Override
    @Transactional
    public void submit(User user, Long courseId, Long itemId, String answer) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не авторизован");
        }

        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        ModuleItem item = courseService.getItem(itemId);

        if (!Objects.equals(item.getModule().getCourse().getId(), courseId)
                || item.getItemType() != ModuleItem.ItemType.PRACTICE) {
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
            log.info("Создан новый ответ на практику {} пользователем {}", itemId, user.getEmail());
            return;
        }

        PracticeSubmission existingSubmission = lastSubmissionOpt.get();

        if (existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.APPROVED) {
            log.info("Практика {} уже зачтена для пользователя {}, повторное сохранение пропущено", itemId, user.getEmail());
            return;
        }

        if (existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.SUBMITTED
                || existingSubmission.getStatus() == PracticeSubmission.ReviewStatus.REVISION_NEEDED) {
            existingSubmission.setStudentAnswer(cleanAnswer);
            existingSubmission.setStatus(PracticeSubmission.ReviewStatus.SUBMITTED);
            practiceSubmissionRepository.save(existingSubmission);
            log.info("Обновлен ответ на практику {} пользователем {} (статус SUBMITTED)", itemId, user.getEmail());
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
        submission.setReviewedAt(LocalDateTime.now());

        practiceSubmissionRepository.save(submission);
        log.info("Куратор {} проверил задание {} со статусом {}", curator.getEmail(), id, newStatus);
    }

    private PracticeSubmission findSubmissionAndCheckCuratorAccess(Long id, User curator) {
        PracticeSubmission submission = practiceSubmissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено"));

        boolean isAdmin = curator.getRole() == User.Role.ADMIN;
        boolean isAssignedCurator = submission.getEnrollment() != null
                && submission.getEnrollment().getAssignedCurator() != null
                && Objects.equals(submission.getEnrollment().getAssignedCurator().getId(), curator.getId());

        if (!isAdmin && !isAssignedCurator) {
            log.warn("Отказ в доступе: пользователь {} попытался проверить чужое задание {}", curator.getEmail(), id);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "У вас нет прав для проверки этого задания");
        }

        return submission;
    }

}
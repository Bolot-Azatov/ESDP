package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.QuizCorrectAnswerView;
import org.test.esdp.dto.QuizOptionView;
import org.test.esdp.dto.QuizQuestionForm;
import org.test.esdp.dto.QuizQuestionView;
import org.test.esdp.dto.QuizResultView;
import org.test.esdp.dto.QuizView;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.QuizAttempt;
import org.test.esdp.model.QuizOption;
import org.test.esdp.model.QuizQuestion;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.ModuleItemRepository;
import org.test.esdp.repository.QuizAttemptRepository;
import org.test.esdp.repository.QuizQuestionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;
import org.test.esdp.service.QuizService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuizServiceImpl implements QuizService {

    private static final int MAX_ATTEMPTS_PER_DAY = 3;
    private static final Duration ATTEMPT_WINDOW = Duration.ofHours(24);
    private static final Duration RETAKE_COOLDOWN = Duration.ofMinutes(10);

    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final ModuleItemRepository moduleItemRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final EnrollmentRepository enrollmentRepository;
    private final ProgressService progressService;
    private final MessageSourceAccessor messages;

    @Override
    @Transactional(readOnly = true)
    public ModuleItem getControlItem(Long itemId) {
        ModuleItem item = moduleItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Элемент не найден"));

        if (item.getItemType() != ModuleItem.ItemType.CONTROL) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Элемент не является тестом");
        }

        return item;
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizQuestion> getQuestions(Long itemId) {
        return quizQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(itemId);
    }

    @Override
    @Transactional
    public void addQuestion(Long itemId, QuizQuestionForm form) {
        ModuleItem item = getControlItem(itemId);
        List<QuizQuestion> existing = quizQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(itemId);
        int orderIndex = existing.isEmpty() ? 1 : existing.get(existing.size() - 1).getOrderIndex() + 1;

        QuizQuestion question = QuizQuestion.builder()
                .moduleItem(item)
                .text(form.getText().trim())
                .orderIndex(orderIndex)
                .build();

        List<String> options = form.getOptions();
        for (int i = 0; i < options.size(); i++) {
            String text = options.get(i);
            if (text == null || text.isBlank()) {
                continue;
            }
            question.getOptions().add(QuizOption.builder()
                    .question(question)
                    .text(text.trim())
                    .isCorrect(form.getCorrectIndex() != null && form.getCorrectIndex() == i)
                    .build());
        }

        long correct = question.getOptions().stream().filter(QuizOption::getIsCorrect).count();
        if (question.getOptions().size() < 2 || correct != 1) {
            throw new IllegalArgumentException("Нужно минимум два варианта и один правильный");
        }

        quizQuestionRepository.save(question);
        log.info("К тесту {} добавлен вопрос {}", itemId, question.getId());
    }

    @Override
    @Transactional
    public Long deleteQuestion(Long questionId) {
        QuizQuestion question = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Вопрос не найден"));

        Long itemId = question.getModuleItem().getId();
        quizQuestionRepository.delete(question);
        log.info("Из теста {} удалён вопрос {}", itemId, questionId);
        return itemId;
    }

    @Override
    @Transactional(readOnly = true)
    public QuizView buildQuiz(ModuleItem item, Enrollment enrollment) {
        List<QuizQuestion> questions = quizQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(item.getId());

        List<QuizQuestionView> views = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            QuizQuestion question = questions.get(i);
            List<QuizOptionView> options = question.getOptions().stream()
                    .map(option -> new QuizOptionView(option.getId(), option.getText()))
                    .toList();
            views.add(new QuizQuestionView(question.getId(), i + 1, question.getText(), options));
        }

        QuizResultView lastResult = null;
        List<QuizCorrectAnswerView> correctAnswers = List.of();
        AttemptAvailability availability = new AttemptAvailability(true, false, 0, MAX_ATTEMPTS_PER_DAY);
        boolean passed = false;

        if (enrollment != null) {
            var last = quizAttemptRepository
                    .findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(enrollment.getId(), item.getId());
            lastResult = last.map(QuizResultView::from).orElse(null);
            passed = quizAttemptRepository.existsByEnrollmentIdAndModuleItemIdAndPassedTrue(enrollment.getId(), item.getId());

            if (passed) {
                availability = new AttemptAvailability(false, false, 0, 0);
                correctAnswers = questions.stream()
                        .map(question -> new QuizCorrectAnswerView(
                                question.getText(),
                                question.getOptions().stream()
                                        .filter(option -> Boolean.TRUE.equals(option.getIsCorrect()))
                                        .map(QuizOption::getText)
                                        .findFirst()
                                        .orElse("")
                        ))
                        .toList();
            } else {
                availability = getAttemptAvailability(enrollment.getId(), item.getId(), last.orElse(null), LocalDateTime.now());
            }
        }

        return new QuizView(views, lastResult, correctAnswers, passed,
                availability.canAttempt(), availability.dailyLimitReached(),
                availability.minutesUntilNextAttempt(), availability.attemptsRemaining());
    }

    @Override
    @Transactional
    public QuizAttempt submit(User user, Long courseId, Long itemId, Map<Long, Long> answers) {
        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null || item.getItemType() != ModuleItem.ItemType.CONTROL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Элемент не является тестом данного курса");
        }

        enrollmentRepository.findByIdForUpdate(enrollment.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        // Enforce limits on the server, even if someone bypasses the disabled form.
        if (quizAttemptRepository.existsByEnrollmentIdAndModuleItemIdAndPassedTrue(enrollment.getId(), itemId)) {
            throw new IllegalArgumentException(messages.getMessage("quiz.error.alreadyPassed"));
        }

        LocalDateTime now = LocalDateTime.now();
        QuizAttempt lastAttempt = quizAttemptRepository
                .findFirstByEnrollmentIdAndModuleItemIdOrderByCreatedAtDescIdDesc(enrollment.getId(), itemId)
                .orElse(null);
        AttemptAvailability availability = getAttemptAvailability(enrollment.getId(), itemId, lastAttempt, now);
        if (!availability.canAttempt()) {
            String key = availability.dailyLimitReached() ? "quiz.error.dailyLimit" : "quiz.error.cooldown";
            throw new IllegalArgumentException(messages.getMessage(key,
                    new Object[]{availability.minutesUntilNextAttempt()}));
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(itemId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException(messages.getMessage("quiz.error.empty"));
        }

        int correctCount = 0;
        for (QuizQuestion question : questions) {
            Long optionId = answers == null ? null : answers.get(question.getId());
            QuizOption chosen = question.getOptions().stream()
                    .filter(option -> option.getId().equals(optionId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(messages.getMessage("quiz.error.incomplete")));
            if (Boolean.TRUE.equals(chosen.getIsCorrect())) {
                correctCount++;
            }
        }

        int totalCount = questions.size();
        int scorePercent = correctCount * 100 / totalCount;
        boolean passed = scorePercent >= QuizAttempt.PASS_PERCENT;

        QuizAttempt attempt = quizAttemptRepository.save(QuizAttempt.builder()
                .enrollment(enrollment)
                .moduleItem(item)
                .correctCount(correctCount)
                .totalCount(totalCount)
                .scorePercent(scorePercent)
                .passed(passed)
                .build());

        if (passed) {
            progressService.completeItem(enrollment, item);
        }

        log.info("Пользователь {} прошёл тест {}: {} из {} ({}%)", user.getId(), itemId, correctCount, totalCount, scorePercent);
        return attempt;
    }

    private AttemptAvailability getAttemptAvailability(
            Long enrollmentId, Long itemId, QuizAttempt lastAttempt, LocalDateTime now) {

        LocalDateTime since = now.minus(ATTEMPT_WINDOW);
        long used = quizAttemptRepository.countByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqual(
                enrollmentId, itemId, since);
        int remaining = (int) Math.max(0, MAX_ATTEMPTS_PER_DAY - used);

        if (used >= MAX_ATTEMPTS_PER_DAY) {
            QuizAttempt oldestInWindow = quizAttemptRepository
                    .findFirstByEnrollmentIdAndModuleItemIdAndCreatedAtGreaterThanEqualOrderByCreatedAtAscIdAsc(
                            enrollmentId, itemId, since)
                    .orElse(null);
            long minutes = oldestInWindow == null || oldestInWindow.getCreatedAt() == null
                    ? 1
                    : minutesUntil(now, oldestInWindow.getCreatedAt().plus(ATTEMPT_WINDOW));
            // The next attempt must also respect the pause after the latest submission.
            if (lastAttempt != null && lastAttempt.getCreatedAt() != null) {
                LocalDateTime afterCooldown = lastAttempt.getCreatedAt().plus(RETAKE_COOLDOWN);
                if (afterCooldown.isAfter(now)) {
                    minutes = Math.max(minutes, minutesUntil(now, afterCooldown));
                }
            }
            return new AttemptAvailability(false, true, minutes, 0);
        }

        if (lastAttempt != null && lastAttempt.getCreatedAt() != null) {
            LocalDateTime nextAttemptAt = lastAttempt.getCreatedAt().plus(RETAKE_COOLDOWN);
            if (nextAttemptAt.isAfter(now)) {
                return new AttemptAvailability(false, false, minutesUntil(now, nextAttemptAt), remaining);
            }
        }

        return new AttemptAvailability(true, false, 0, remaining);
    }

    private long minutesUntil(LocalDateTime now, LocalDateTime until) {
        long remainingSeconds = Math.max(0, Duration.between(now, until).getSeconds());
        return Math.max(1, (remainingSeconds + 59) / 60);
    }

    private record AttemptAvailability(
            boolean canAttempt,
            boolean dailyLimitReached,
            long minutesUntilNextAttempt,
            int attemptsRemaining) {
    }
}

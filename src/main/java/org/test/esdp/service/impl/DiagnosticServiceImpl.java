package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DiagnosticOption;
import org.test.esdp.dto.DiagnosticQuestion;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.dto.ItemText;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.DiagnosticSubmission;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.ContentTranslationService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.DiagnosticService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProgressService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiagnosticServiceImpl implements DiagnosticService {

    private static final int MAX_OPTION_SCORE = 3;
    private static final Pattern NUMBER_PREFIX = Pattern.compile("^\\s*\\d+[.)](\\s+|$)");

    private final DiagnosticSubmissionRepository diagnosticSubmissionRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;
    private final ContentTranslationService contentTranslationService;
    private final MarkdownService markdownService;
    private final MessageSourceAccessor messages;

    @Override
    public List<DiagnosticQuestion> parseQuestions(String content) {
        List<DiagnosticQuestion> questions = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return questions;
        }

        List<DiagnosticOption> options = options();
        for (String line : content.split("\\R")) {
            String text = markdownService.toPlainText(NUMBER_PREFIX.matcher(line).replaceFirst(""));
            if (!text.isBlank()) {
                questions.add(new DiagnosticQuestion(questions.size() + 1, text, options));
            }
        }
        return questions;
    }

    @Override
    @Transactional(readOnly = true)
    public DiagnosticTestView buildTest(ModuleItem item, ItemText text, User user) {
        List<DiagnosticQuestion> questions = parseQuestions(text.getContent());

        Optional<DiagnosticSubmission> last = diagnosticSubmissionRepository
                .findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(user.getId(), item.getId());

        if (last.isPresent()) {
            DiagnosticSubmission submission = last.get();
            return new DiagnosticTestView(item.getId(), text.getTitle(), questions,
                    submission.getTotalScore(), submission.getMaxScore(), true, submission.getLevel());
        }

        return new DiagnosticTestView(item.getId(), text.getTitle(), questions,
                null, questions.size() * MAX_OPTION_SCORE, false, null);
    }

    @Override
    @Transactional
    public void submitTest(User user, Long courseId, Long itemId, Map<Integer, Integer> answers) {
        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null || item.getItemType() != ModuleItem.ItemType.DIAGNOSTIC) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Элемент не является диагностикой данного курса");
        }

        ContentLanguage language = ContentLanguage.from(LocaleContextHolder.getLocale());
        String content = contentTranslationService.getTexts(structure, language).item(item).getContent();
        List<DiagnosticQuestion> questions = parseQuestions(content);

        if (questions.isEmpty()) {
            throw new IllegalArgumentException(messages.getMessage("diagnostic.error.empty"));
        }
        if (answers == null || answers.size() != questions.size()) {
            throw new IllegalArgumentException(messages.getMessage("diagnostic.error.incomplete"));
        }

        int totalScore = 0;
        StringJoiner payload = new StringJoiner(",", "{", "}");
        for (DiagnosticQuestion question : questions) {
            Integer score = answers.get(question.getNumber());
            if (score == null || score < 0 || score > MAX_OPTION_SCORE) {
                throw new IllegalArgumentException(messages.getMessage("diagnostic.error.incomplete"));
            }
            totalScore += score;
            payload.add("\"" + question.getNumber() + "\":" + score);
        }

        int maxScore = questions.size() * MAX_OPTION_SCORE;
        diagnosticSubmissionRepository.save(DiagnosticSubmission.builder()
                .user(user)
                .moduleItem(item)
                .totalScore(totalScore)
                .maxScore(maxScore)
                .answersPayload(payload.toString())
                .build());

        progressService.completeItem(enrollment, item);
        log.info("Пользователь {} прошёл диагностику {}: {} из {}", user.getEmail(), itemId, totalScore, maxScore);
    }

    private List<DiagnosticOption> options() {
        List<DiagnosticOption> options = new ArrayList<>();
        for (int score = 0; score <= MAX_OPTION_SCORE; score++) {
            options.add(new DiagnosticOption(score, messages.getMessage("diagnostic.option." + score)));
        }
        return options;
    }
}

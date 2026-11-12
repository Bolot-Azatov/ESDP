package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DiagnosticOptionForm;
import org.test.esdp.dto.DiagnosticOptionView;
import org.test.esdp.dto.DiagnosticQuestionForm;
import org.test.esdp.dto.DiagnosticQuestionView;
import org.test.esdp.dto.DiagnosticTestView;
import org.test.esdp.model.DiagnosticOption;
import org.test.esdp.model.DiagnosticQuestion;
import org.test.esdp.model.DiagnosticSubmission;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.DiagnosticQuestionRepository;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.service.AccessService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.DiagnosticService;
import org.test.esdp.service.EnrollmentService;
import org.test.esdp.service.ProgressService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiagnosticServiceImpl implements DiagnosticService {

    private final DiagnosticSubmissionRepository diagnosticSubmissionRepository;
    private final DiagnosticQuestionRepository diagnosticQuestionRepository;
    private final AccessService accessService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final ProgressService progressService;
    private final MessageSourceAccessor messages;

    @Override
    @Transactional(readOnly = true)
    public List<DiagnosticQuestion> getQuestions(Long itemId) {
        return diagnosticQuestionRepository.findByModuleItemIdOrderByOrderIndexAscIdAsc(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiagnosticQuestionForm> toForms(Long itemId) {
        List<DiagnosticQuestionForm> forms = new ArrayList<>();
        for (DiagnosticQuestion question : getQuestions(itemId)) {
            DiagnosticQuestionForm form = new DiagnosticQuestionForm();
            form.setText(question.getText());
            question.getOptions().forEach(option ->
                    form.getOptions().add(new DiagnosticOptionForm(option.getText(), option.getScore())));
            forms.add(form);
        }
        return forms;
    }

    @Override
    @Transactional
    public void saveQuestions(ModuleItem item, List<DiagnosticQuestionForm> forms) {
        diagnosticQuestionRepository.deleteAll(getQuestions(item.getId()));
        diagnosticQuestionRepository.flush();

        int questionIndex = 0;
        for (DiagnosticQuestionForm form : forms) {
            if (form == null || form.getText() == null || form.getText().isBlank()) {
                continue;
            }

            DiagnosticQuestion question = DiagnosticQuestion.builder()
                    .moduleItem(item)
                    .text(form.getText().trim())
                    .orderIndex(++questionIndex)
                    .build();

            for (DiagnosticOptionForm optionForm : form.getOptions()) {
                if (optionForm == null || optionForm.getText() == null || optionForm.getText().isBlank()
                        || optionForm.getScore() == null) {
                    continue;
                }
                question.getOptions().add(DiagnosticOption.builder()
                        .question(question)
                        .text(optionForm.getText().trim())
                        .score(optionForm.getScore())
                        .orderIndex(question.getOptions().size() + 1)
                        .build());
            }

            diagnosticQuestionRepository.save(question);
        }

        log.info("В диагностике {} сохранено вопросов: {}", item.getId(), questionIndex);
    }

    @Override
    public int maxScore(List<DiagnosticQuestion> questions) {
        return questions.stream()
                .filter(question -> !question.getOptions().isEmpty())
                .mapToInt(DiagnosticQuestion::getMaxScore)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public DiagnosticTestView buildTest(ModuleItem item, User user) {
        List<DiagnosticQuestion> questions = answerableQuestions(item.getId());

        List<DiagnosticQuestionView> views = new ArrayList<>();
        for (DiagnosticQuestion question : questions) {
            List<DiagnosticOptionView> options = question.getOptions().stream()
                    .map(option -> new DiagnosticOptionView(option.getId(), option.getText(), option.getScore()))
                    .toList();
            views.add(new DiagnosticQuestionView(question.getId(), views.size() + 1, question.getText(), options));
        }

        Optional<DiagnosticSubmission> last = diagnosticSubmissionRepository
                .findFirstByUserIdAndModuleItemIdOrderByCreatedAtDescIdDesc(user.getId(), item.getId());

        if (last.isPresent()) {
            DiagnosticSubmission submission = last.get();
            return new DiagnosticTestView(item.getId(), views,
                    submission.getTotalScore(), submission.getMaxScore(), true, submission.getLevel());
        }

        return new DiagnosticTestView(item.getId(), views, null, maxScore(questions), false, null);
    }

    @Override
    @Transactional
    public void submitTest(User user, Long courseId, Long itemId, Map<Long, Long> answers) {
        accessService.checkAccess(user, courseId);

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Зачисление на курс не найдено"));

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null || item.getItemType() != ModuleItem.ItemType.DIAGNOSTIC) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Элемент не является диагностикой данного курса");
        }

        List<DiagnosticQuestion> questions = answerableQuestions(itemId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException(messages.getMessage("diagnostic.error.empty"));
        }

        int totalScore = 0;
        StringJoiner payload = new StringJoiner(",", "{", "}");
        for (DiagnosticQuestion question : questions) {
            Long optionId = answers == null ? null : answers.get(question.getId());
            DiagnosticOption chosen = question.getOptions().stream()
                    .filter(option -> option.getId().equals(optionId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(messages.getMessage("diagnostic.error.incomplete")));
            totalScore += chosen.getScore();
            payload.add("\"" + question.getId() + "\":" + chosen.getId());
        }

        int maxScore = maxScore(questions);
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

    private List<DiagnosticQuestion> answerableQuestions(Long itemId) {
        return getQuestions(itemId).stream()
                .filter(question -> !question.getOptions().isEmpty())
                .toList();
    }
}

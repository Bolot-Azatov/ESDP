package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.CourseTexts;
import org.test.esdp.dto.ItemText;
import org.test.esdp.dto.ModuleView;
import org.test.esdp.dto.PracticeSubmissionView;
import org.test.esdp.model.*;
import org.test.esdp.service.*;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class LessonController {

    private final UserService userService;
    private final AccessService accessService;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final EnrollmentService enrollmentService;
    private final PracticeService practiceService;
    private final SupportService supportService;
    private final MarkdownService markdownService;
    private final ContentTranslationService contentTranslationService;
    private final DiagnosticService diagnosticService;
    private final RitualService ritualService;
    private final TrainingService trainingService;
    private final QuizService quizService;
    private final VideoPositionService videoPositionService;

    @GetMapping("/learn/{courseId}/lessons/{itemId}")
    public String getLesson(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "false") boolean retake,
            Authentication authentication,
            Locale locale,
            Model model
    ) {

        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        ModuleView module = structure.moduleOf(item);

        if (module == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Урок не найден в этом курсе"
            );
        }

        Optional<Enrollment> enrollmentOptional =
                enrollmentService.findByUserIdAndCourseId(
                        user.getId(),
                        courseId
                );

        Set<Long> completedIds = Set.of();
        boolean canComplete = false;
        int progressPercent = 0;

        if (enrollmentOptional.isPresent()) {

            Enrollment enrollment = enrollmentOptional.get();

            progressService.markOpened(enrollment, item);

            completedIds = progressService.getCompletedIds(
                    enrollment.getId()
            );

            progressPercent = progressService.getProgressPercent(
                    enrollment,
                    structure
            );

            canComplete = true;

            if (item.getItemType() == ModuleItem.ItemType.PRACTICE) {
                practiceService.getLast(enrollment.getId(), item.getId())
                        .ifPresent(submission -> model.addAttribute("submission", submission));
            }
        }

        ModuleItem nextItem = progressService.getNextItem(
                structure,
                item
        );

        CourseTexts texts = contentTranslationService.getTexts(structure, ContentLanguage.from(locale));
        ItemText itemText = texts.item(item);

        if (item.getItemType() == ModuleItem.ItemType.DIAGNOSTIC) {
            model.addAttribute("diagnostic", diagnosticService.buildTest(item, user));
            model.addAttribute("retake", retake);
        }

        if (item.getItemType() == ModuleItem.ItemType.CONTROL) {
            model.addAttribute("quiz", quizService.buildQuiz(item, enrollmentOptional.orElse(null)));
            model.addAttribute("retake", retake);
        }

        model.addAttribute("structure", structure);
        model.addAttribute("item", item);
        model.addAttribute("tx", texts);
        model.addAttribute("itemText", itemText);
        model.addAttribute("moduleText", texts.module(module.getModule()));
        model.addAttribute("contentHtml", markdownService.toHtml(itemText.getContent()));
        model.addAttribute("module", module);
        model.addAttribute("completedIds", completedIds);
        model.addAttribute("doneModules", structure.completedModuleNumbers(completedIds));
        model.addAttribute("nextItem", nextItem);
        model.addAttribute("canComplete", canComplete);
        model.addAttribute("progressPercent", progressPercent);

        if (itemText.getVideoUrl() != null && !itemText.getVideoUrl().isBlank()) {
            model.addAttribute("videoPositionSeconds", videoPositionService.getPosition(user, itemId));
        }

        if (item.getItemType() == ModuleItem.ItemType.NEURO_RITUAL) {
            Optional<NeuroRitual> ritualOpt = ritualService.findByModuleItemId(item.getId());
            if (ritualOpt.isPresent()) {
                NeuroRitual ritual = ritualOpt.get();
                model.addAttribute("ritual", ritual);
                model.addAttribute("ritualInstructionsHtml", markdownService.toHtml(ritual.getInstructions()));
                model.addAttribute("ritualDoneToday", ritualService.isDoneToday(user, ritual.getId()));
            }
        }

        if (item.getItemType() == ModuleItem.ItemType.NEURO_TRAINING) {
            trainingService.getLastResult(user, item.getId())
                    .ifPresent(log -> model.addAttribute("trainingLast", log));
            trainingService.getBestResult(user, item.getId())
                    .ifPresent(log -> model.addAttribute("trainingBest", log));
        }

        return "lesson";
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/complete")
    public String completeLesson(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            Authentication authentication
    ) {

        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        CourseStructure structure = courseService.getStructure(courseId);
        ModuleItem item = courseService.getItem(itemId);

        if (structure.moduleOf(item) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Урок не найден в этом курсе"
            );
        }

        Optional<Enrollment> enrollmentOptional =
                enrollmentService.findByUserIdAndCourseId(
                        user.getId(),
                        courseId
                );

        if (enrollmentOptional.isPresent()) {
            Enrollment enrollment = enrollmentOptional.get();

            if (!canCompleteManually(enrollment, item)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Этот урок завершается только после сдачи задания"
                );
            }

            progressService.completeItem(enrollment, item);
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

    private boolean canCompleteManually(Enrollment enrollment, ModuleItem item) {
        if (item.getItemType() == ModuleItem.ItemType.CONTROL) {
            return quizService.getQuestions(item.getId()).isEmpty();
        }
        if (item.getItemType() == ModuleItem.ItemType.DIAGNOSTIC) {
            return diagnosticService.getQuestions(item.getId()).isEmpty();
        }
        if (item.getItemType() == ModuleItem.ItemType.PRACTICE) {
            Optional<PracticeSubmissionView> last = practiceService.getLast(enrollment.getId(), item.getId());
            return last.isPresent() && last.get().getStatus() == PracticeSubmission.ReviewStatus.APPROVED;
        }
        if (item.getItemType() == ModuleItem.ItemType.NEURO_TRAINING) {
            return false;
        }
        if (item.getItemType() == ModuleItem.ItemType.NEURO_RITUAL) {
            return ritualService.findByModuleItemId(item.getId()).isEmpty();
        }
        return true;
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/practice")
    public String submitPractice(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam(required = false) String answer,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        User user = userService.getByEmail(authentication.getName());

        try {
            practiceService.submit(user, courseId, itemId, answer);
            redirectAttributes.addFlashAttribute("practiceSent", true);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("practiceError", e.getMessage());
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/diagnostic")
    public String submitDiagnostic(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam Map<String, String> params,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        User user = userService.getByEmail(authentication.getName());

        try {
            diagnosticService.submitTest(user, courseId, itemId, choiceAnswersFrom(params));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("diagnosticError", e.getMessage());
            return "redirect:/learn/" + courseId
                    + "/lessons/" + itemId + "?retake=true";
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/quiz")
    public String submitQuiz(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam Map<String, String> params,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        User user = userService.getByEmail(authentication.getName());

        try {
            quizService.submit(user, courseId, itemId, choiceAnswersFrom(params));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("quizError", e.getMessage());
            return "redirect:/learn/" + courseId
                    + "/lessons/" + itemId + "?retake=true";
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

    private Map<Long, Long> choiceAnswersFrom(Map<String, String> params) {
        Map<Long, Long> answers = new HashMap<>();
        params.forEach((name, value) -> {
            if (name.matches("q\\d{1,18}") && value.matches("\\d{1,18}")) {
                answers.put(Long.parseLong(name.substring(1)), Long.parseLong(value));
            }
        });
        return answers;
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/question")
    public String askQuestion(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam(required = false) String text,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {

        User user = userService.getByEmail(authentication.getName());

        try {
            supportService.createThread(user, courseId, itemId, text);
            redirectAttributes.addFlashAttribute("questionSent", true);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("questionError", e.getMessage());
        }

        return "redirect:/learn/" + courseId
                + "/lessons/" + itemId;
    }

    @PostMapping("/learn/{courseId}/rituals/{ritualId}/done")
    public String markRitualDone(
            @PathVariable Long courseId,
            @PathVariable Long ritualId,
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        NeuroRitual ritual = ritualService.getById(ritualId);
        courseService.getVisibleItem(courseId, ritual.getModuleItem().getId());

        ritualService.markDone(user, ritualId);

        Optional<Enrollment> enrollmentOptional = enrollmentService.findByUserIdAndCourseId(user.getId(), courseId);
        if (enrollmentOptional.isPresent()) {
            progressService.completeItem(enrollmentOptional.get(), ritual.getModuleItem());
        }

        return "redirect:/learn/" + courseId + "/lessons/" + ritual.getModuleItem().getId();
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/training")
    public String submitTraining(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam int timeMs,
            @RequestParam int mistakes,
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());

        accessService.checkAccess(user, courseId);

        trainingService.saveResult(user, courseId, itemId, timeMs, mistakes);

        return "redirect:/learn/" + courseId + "/lessons/" + itemId;
    }

    @PostMapping("/learn/{courseId}/lessons/{itemId}/position")
    public ResponseEntity<Void> saveVideoPosition(
            @PathVariable Long courseId,
            @PathVariable Long itemId,
            @RequestParam("seconds") int seconds,
            Authentication authentication
    ) {
        User user = userService.getByEmail(authentication.getName());
        videoPositionService.savePosition(user, courseId, itemId, seconds);
        return ResponseEntity.noContent().build();
    }
}
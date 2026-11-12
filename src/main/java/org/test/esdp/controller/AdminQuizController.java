package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.QuizQuestionForm;
import org.test.esdp.service.QuizService;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AdminQuizController {

    private static final int OPTION_MAX_LENGTH = 500;

    private final QuizService quizService;
    private final MessageSourceAccessor messages;

    @GetMapping("/admin/items/{id}/questions")
    public String questions(@PathVariable Long id, Model model) {
        addPageData(id, model);
        model.addAttribute("questionForm", new QuizQuestionForm());
        return "admin/quiz-questions";
    }

    @PostMapping("/admin/items/{id}/questions")
    public String addQuestion(
            @PathVariable Long id,
            @Valid @ModelAttribute("questionForm") QuizQuestionForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        checkOptions(form, result);

        if (result.hasErrors()) {
            addPageData(id, model);
            return "admin/quiz-questions";
        }

        quizService.addQuestion(id, form);
        redirectAttributes.addFlashAttribute("quizMessage", messages.getMessage("admin.quiz.added"));
        return "redirect:/admin/items/" + id + "/questions";
    }

    @PostMapping("/admin/questions/{id}/delete")
    public String deleteQuestion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long itemId = quizService.deleteQuestion(id);
        redirectAttributes.addFlashAttribute("quizMessage", messages.getMessage("admin.quiz.deleted"));
        return "redirect:/admin/items/" + itemId + "/questions";
    }

    private void checkOptions(QuizQuestionForm form, BindingResult result) {
        List<String> options = form.getOptions();
        if (options == null || options.size() != QuizQuestionForm.OPTION_COUNT) {
            form.setOptions(new ArrayList<>(List.of("", "", "", "")));
            result.rejectValue("options", "admin.quiz.validation.options");
            return;
        }

        long filled = options.stream().filter(option -> option != null && !option.isBlank()).count();
        if (filled < 2) {
            result.rejectValue("options", "admin.quiz.validation.options");
        }

        if (options.stream().anyMatch(option -> option != null && option.trim().length() > OPTION_MAX_LENGTH)) {
            result.rejectValue("options", "admin.quiz.validation.optionSize");
        }

        Integer correct = form.getCorrectIndex();
        if (correct == null || correct < 0 || correct >= options.size()
                || options.get(correct) == null || options.get(correct).isBlank()) {
            result.rejectValue("correctIndex", "admin.quiz.validation.correct");
        }
    }

    private void addPageData(Long itemId, Model model) {
        model.addAttribute("item", quizService.getControlItem(itemId));
        model.addAttribute("questions", quizService.getQuestions(itemId));
    }
}

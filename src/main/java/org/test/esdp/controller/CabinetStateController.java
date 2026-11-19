package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.StateForm;
import org.test.esdp.model.StateAssessment;
import org.test.esdp.model.StateScale;
import org.test.esdp.model.User;
import org.test.esdp.service.StateService;
import org.test.esdp.service.UserService;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class CabinetStateController {

    private final StateService stateService;
    private final UserService userService;

    @ModelAttribute
    public void addScale(Model model) {
        model.addAttribute("scaleMin", StateScale.MIN);
        model.addAttribute("scaleMax", StateScale.MAX);
        model.addAttribute("scaleMiddle", StateScale.MIDDLE);
    }

    @GetMapping("/cabinet/state")
    public String statePage(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        if (!model.containsAttribute("stateForm")) {
            StateForm form = new StateForm();
            Optional<StateAssessment> todayOpt = stateService.getToday(user);
            if (todayOpt.isPresent()) {
                StateAssessment assessment = todayOpt.get();
                form.setEnergyLevel(assessment.getEnergyLevel());
                form.setMentalClarity(assessment.getMentalClarity());
                form.setStressLevel(assessment.getStressLevel());
                form.setSleepQuality(assessment.getSleepQuality());
                form.setNotes(assessment.getNotes());
            }
            model.addAttribute("stateForm", form);
        }

        model.addAttribute("hasToday", stateService.getToday(user).isPresent());
        model.addAttribute("comparison", stateService.getWeekComparison(user));
        model.addAttribute("historyPage", stateService.getHistory(user, page, 30));

        return "cabinet/state";
    }

    @PostMapping("/cabinet/state")
    public String saveState(
            @Valid @ModelAttribute("stateForm") StateForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.getByEmail(authentication.getName());

        if (bindingResult.hasErrors()) {
            model.addAttribute("hasToday", stateService.getToday(user).isPresent());
            model.addAttribute("comparison", stateService.getWeekComparison(user));
            model.addAttribute("historyPage", stateService.getHistory(user, 0, 30));
            return "cabinet/state";
        }

        stateService.saveToday(user, form);
        redirectAttributes.addFlashAttribute("stateSaved", true);
        return "redirect:/cabinet/state";
    }
}
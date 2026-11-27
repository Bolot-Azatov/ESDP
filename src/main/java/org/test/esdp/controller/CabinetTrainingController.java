package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.NeuroTrainingLog;
import org.test.esdp.model.User;
import org.test.esdp.service.TrainingService;
import org.test.esdp.service.UserService;

import java.util.Optional;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CabinetTrainingController {

    private final TrainingService trainingService;
    private final UserService userService;

    @GetMapping("/cabinet/trainings")
    public String trainings(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model
    ) {
        User user = userService.getByEmail(authentication.getName());

        Page<NeuroTrainingLog> historyPage = trainingService.getHistory(user, page, 20);
        Optional<NeuroTrainingLog> bestOpt = trainingService.getBestOverall(user);
        Optional<ModuleItem> itemOpt = trainingService.findFirstTrainingItem(user);
        List<NeuroTrainingLog> lastAttempts = trainingService.getLastAttempts(user);
        model.addAttribute("lastAttempts", lastAttempts);
        if (lastAttempts.size() >= 2) {
            int bestChartTimeMs = lastAttempts.stream()
                    .mapToInt(NeuroTrainingLog::getReactionTimeMs)
                    .min().orElseThrow();
            model.addAttribute("bestChartTimeMs", bestChartTimeMs);
        }

        model.addAttribute("historyPage", historyPage);
        bestOpt.ifPresent(best -> model.addAttribute("best", best));
        itemOpt.ifPresent(item -> model.addAttribute("trainingItem", item));

        return "cabinet/trainings";
    }
}
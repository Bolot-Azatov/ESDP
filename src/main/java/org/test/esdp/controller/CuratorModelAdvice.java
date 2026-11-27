package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.test.esdp.model.User;
import org.test.esdp.service.CuratorDashboardService;
import org.test.esdp.service.UserService;

@ControllerAdvice(assignableTypes = {
        CuratorController.class,
        CuratorQuestionController.class,
        CuratorSubmissionController.class
})
@RequiredArgsConstructor
public class CuratorModelAdvice {

    private final CuratorDashboardService curatorDashboardService;
    private final UserService userService;

    @ModelAttribute
    public void curatorCounters(Authentication authentication, Model model) {
        long submissions = 0;
        long questions = 0;

        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            try {
                User user = userService.getByEmail(authentication.getName());
                submissions = curatorDashboardService.countWaitingSubmissions(user);
                questions = curatorDashboardService.countWaitingQuestions(user);
            } catch (UsernameNotFoundException e) {
                submissions = 0;
                questions = 0;
            }
        }

        model.addAttribute("curatorWaitingSubmissions", submissions);
        model.addAttribute("curatorWaitingQuestions", questions);
    }
}

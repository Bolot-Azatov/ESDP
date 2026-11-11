package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.test.esdp.service.PracticeService;
import org.test.esdp.service.UserService;

// Число непрочитанных рецензий для бейджа «Мои практики» в меню кабинета (128.5).
// Только для страниц кабинета, чтобы не считать на каждой странице сайта.
@ControllerAdvice(assignableTypes = {
        CabinetController.class,
        CabinetOrderController.class,
        CabinetMessageController.class,
        CabinetPracticeController.class,
        CabinetRitualController.class,
        CabinetStateController.class,
        CabinetTrainingController.class,
        ProfileController.class
})
@RequiredArgsConstructor
public class CabinetModelAdvice {

    private final PracticeService practiceService;
    private final UserService userService;

    @ModelAttribute("unviewedFeedbackCount")
    public long unviewedFeedbackCount(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return 0;
        }
        try {
            return practiceService.countUnviewedFeedback(userService.getByEmail(authentication.getName()));
        } catch (UsernameNotFoundException e) {
            return 0;
        }
    }
}

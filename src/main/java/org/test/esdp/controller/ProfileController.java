package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.ChangePasswordForm;
import org.test.esdp.dto.ProfileForm;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.WrongPasswordException;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.UserService;
import org.test.esdp.model.User;
import org.springframework.http.HttpHeaders;
import org.test.esdp.service.UserSessionService;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final UserSessionService userSessionService;
    private final TelegramBotService telegramBotService;

    @ModelAttribute("telegramEnabled")
    public boolean telegramEnabled() {
        return telegramBotService.isEnabled();
    }

    @GetMapping("/cabinet/profile")
    public String profile(Authentication authentication, Model model) {

        User user = userService.getByEmail(authentication.getName());

        model.addAttribute("profileUser", user);

        ProfileForm profileForm = new ProfileForm();
        profileForm.setName(user.getFirstName());
        profileForm.setLastName(user.getLastName());
        profileForm.setPhone(user.getPhone());

        model.addAttribute("profileForm", profileForm);
        model.addAttribute("changePasswordForm", new ChangePasswordForm());


        return "profile/profile";
    }

    @PostMapping("/cabinet/profile")
    public String updateProfile(
            @Valid @ModelAttribute("profileForm") ProfileForm form,
            BindingResult result,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            User user = userService.getByEmail(authentication.getName());
            model.addAttribute("profileUser", user);
            model.addAttribute("changePasswordForm", new ChangePasswordForm());


            return "profile/profile";
        }

        userService.updateProfile(authentication.getName(), form);

        redirectAttributes.addFlashAttribute("profileSaved", true);

        return "redirect:/cabinet/profile";
    }



    @PostMapping("/cabinet/profile/password")
    public String changePassword(
            @Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
            BindingResult result,
            Authentication authentication,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (!result.hasErrors()) {
            try {
                userService.changePassword(authentication.getName(), form);
                HttpSession session = request.getSession(false);
                String currentSessionId = session != null ? session.getId() : null;
                User user = userService.getByEmail(authentication.getName());
                userSessionService.expireOtherSessions(user, currentSessionId);
            } catch (WrongPasswordException ex) {
                result.rejectValue(
                        "oldPassword",
                        "password.wrong",
                        "Неверный текущий пароль"
                );

            } catch (PasswordMismatchException ex) {
                result.rejectValue(
                        "confirmPassword",
                        "password.mismatch",
                        "Пароли не совпадают"
                );
            }
        }

        if (result.hasErrors()) {
            User user = userService.getByEmail(authentication.getName());

            model.addAttribute("profileUser", user);

            ProfileForm profileForm = new ProfileForm();
            profileForm.setName(user.getFirstName());
            profileForm.setLastName(user.getLastName());
            profileForm.setPhone(user.getPhone());

            model.addAttribute("profileForm", profileForm);

            return "profile/profile";
        }

        redirectAttributes.addFlashAttribute("passwordChanged", true);

        return "redirect:/cabinet/profile";
    }


}
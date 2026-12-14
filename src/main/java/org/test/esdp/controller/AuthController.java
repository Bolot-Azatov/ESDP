package org.test.esdp.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.exception.EmailAlreadyExistsException;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.exception.ResendTooSoonException;
import org.test.esdp.service.EmailVerificationService;
import org.test.esdp.service.PasswordResetService;
import org.test.esdp.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.model.User;
import org.test.esdp.dto.ResetPasswordForm;
import org.test.esdp.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private static final int REGISTER_LIMIT = 5;
    private static final int RESET_PASSWORD_LIMIT = 10;

    private final UserService userService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;
    private final RateLimitService rateLimitService;
    private final CaptchaService captchaService;

    @GetMapping("/register")
    public String register(Model model) {
        if (isLoggedIn(model)) {
            return "redirect:/cabinet";
        }
        model.addAttribute("registerForm", new RegisterForm());

        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm registerForm,
                           BindingResult bindingResult,
                           Model model,
                           HttpServletRequest request,
                           HttpServletResponse response) {
        if (isLoggedIn(model)) {
            return "redirect:/cabinet";
        }
        if(bindingResult.hasErrors()) {
            return "register";
        }
        try {
            rateLimitService.acquireAll(
                    new RateLimitService.Rule(
                            "register:ip:" + request.getRemoteAddr(),
                            REGISTER_LIMIT,
                            Duration.ofHours(1)
                    )
            );
        } catch (RateLimitExceededException ex) {
            rejectByRateLimit(ex, response, model);
            return "register";
        }
        if (captchaService.rejects(request)) {
            model.addAttribute("captchaError", true);
            return "register";
        }
        try{
            userService.register(registerForm);
        } catch (EmailAlreadyExistsException ex) {
            bindingResult.rejectValue(
                    "email",
                    "auth.register.email.exists"
            );
            return "register";
        } catch (PasswordMismatchException ex) {
            bindingResult.rejectValue(
                    "confirmPassword",
                    "auth.password.mismatch"
            );
            return "register";
        }

        return "redirect:/login?registered";

    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String registered,
                        @RequestParam(required = false) String reset,
                        HttpServletRequest request,
                        @RequestParam(required = false) String captcha,
                        Model model) {
        if (isLoggedIn(model)) {
            return "redirect:/cabinet";
        }
        String loginEmail = "";
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object stored = session.getAttribute("lastFailedLoginEmail");
            session.removeAttribute("lastFailedLoginEmail");
            if (error != null && stored instanceof String email) {
                loginEmail = email;
            }
        }
        model.addAttribute("loginEmail", loginEmail);
        model.addAttribute("error", error != null);
        model.addAttribute("registered", registered != null);
        model.addAttribute("reset", reset != null);
        model.addAttribute("captchaError", captcha != null);

        return "login";
    }


    @PostMapping("/login-rate-limited")
    public String loginRateLimited(
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {

        Object rateLimitMinutes =
                request.getAttribute("rateLimitMinutes");

        if (rateLimitMinutes == null) {
            return "redirect:/login";
        }

        response.setStatus(429);

        model.addAttribute("error", false);
        model.addAttribute("registered", false);
        model.addAttribute("reset", false);
        model.addAttribute("rateLimitMinutes", rateLimitMinutes);

        return "login";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam(required = false) String email,
            Model model,
            HttpServletResponse response,
            HttpServletRequest request
    ) {

        if (email == null || email.isBlank()) {
            model.addAttribute("emailError", true);
            return "forgot-password";
        }

        try {
            if (passwordResetService.requestResetWithCaptcha(
                    email, request.getRemoteAddr(), () -> captchaService.rejects(request))) {
                model.addAttribute("captchaError", true);
                model.addAttribute("email", email);
                return "forgot-password";
            }

        } catch (RateLimitExceededException ex) {

            response.setStatus(429);

            response.setHeader(
                    "Retry-After",
                    String.valueOf(ex.getRemainingSeconds())
            );

            model.addAttribute(
                    "rateLimitMinutes",
                    ex.getRemainingMinutes()
            );

            model.addAttribute("email", email);

            return "forgot-password";
        }

        return "forgot-password-sent";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(required = false) String token, Model model) {
        if (token == null || token.isBlank()) {
            return "reset-password-invalid";
        }

        if (!passwordResetService.isValid(token)) {
            return "reset-password-invalid";
        }

        ResetPasswordForm resetPasswordForm = new ResetPasswordForm();
        resetPasswordForm.setToken(token);
        model.addAttribute("resetPasswordForm", resetPasswordForm);

        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@Valid @ModelAttribute("resetPasswordForm") ResetPasswordForm resetPasswordForm,
                                BindingResult bindingResult,
                                Model model,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        try {
            rateLimitService.acquireAll(
                    new RateLimitService.Rule(
                            "reset-password:ip:" + request.getRemoteAddr(),
                            RESET_PASSWORD_LIMIT,
                            Duration.ofHours(1)
                    )
            );
        } catch (RateLimitExceededException ex) {
            rejectByRateLimit(ex, response, model);
            return "reset-password";
        }

        String token = resetPasswordForm.getToken();

        if (token == null || token.isBlank() || !passwordResetService.isValid(token)) {
            return "reset-password-invalid";
        }

        if (bindingResult.hasErrors()) {
            return "reset-password";
        }

        if (!resetPasswordForm.getPassword()
                .equals(resetPasswordForm.getConfirmPassword())) {

            bindingResult.rejectValue(
                    "confirmPassword",
                    "auth.password.mismatch"
            );

            return "reset-password";
        }

        try {
            passwordResetService.resetPassword(resetPasswordForm.getToken(), resetPasswordForm.getPassword());
        } catch (InvalidTokenException e) {
            log.warn("Ошибка смены пароля: недействительный токен");
            return "reset-password-invalid";
        }

        return "redirect:/login?reset";
    }

    @GetMapping("/verify")
    public String verify(@RequestParam(required = false) String token, Model model) {
        boolean verified = false;
        boolean alreadyVerified = false;

        if (token != null && !token.isBlank()) {
            try {
                alreadyVerified = !emailVerificationService.verifyToken(token);
                verified = true;
            } catch (InvalidTokenException e) {
                log.warn("Ошибка верификации: недействительный токен");
                verified = false;
            }
        }

        model.addAttribute("verified", verified);
        model.addAttribute("alreadyVerified", alreadyVerified);
        return "verify-result";
    }

    @GetMapping("/verify-email")
    public String verifyEmailNotice(Model model) {
        User user = (User) model.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/login";
        }
        if (Boolean.TRUE.equals(user.getIsEmailVerified())) {
            return "redirect:/cabinet";
        }

        return "verify-email";
    }

    @PostMapping("/verify/resend")
    public String resendVerification(Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = userService.getByEmail(authentication.getName());
        try {
            if (emailVerificationService.resend(user)) {
                redirectAttributes.addFlashAttribute("verificationSent", true);
            } else {
                redirectAttributes.addFlashAttribute("verificationFailed", true);
            }
        } catch (ResendTooSoonException e) {
            redirectAttributes.addFlashAttribute("resendSecondsLeft", e.getSecondsLeft());
        }

        return "redirect:/verify-email";
    }

    private void rejectByRateLimit(RateLimitExceededException ex, HttpServletResponse response, Model model) {
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(ex.getRemainingSeconds()));
        model.addAttribute("rateLimitMinutes", ex.getRemainingMinutes());
    }

    private boolean isLoggedIn(Model model) {
        return model.getAttribute("currentUser") != null;
    }
}

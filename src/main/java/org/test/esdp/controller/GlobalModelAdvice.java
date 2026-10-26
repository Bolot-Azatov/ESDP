package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.test.esdp.exception.CourseAccessDeniedException;
import org.test.esdp.model.User;
import org.test.esdp.service.UserService;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final UserService userService;

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }

        try {
            return userService.getByEmail(authentication.getName());
        } catch (UsernameNotFoundException e) {
            return null;
        }
    }

    @ExceptionHandler(CourseAccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String courseAccessDenied(CourseAccessDeniedException ex, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", currentUser(authentication));
        model.addAttribute("courseId", ex.getCourseId());
        return "course-unavailable";
    }
}
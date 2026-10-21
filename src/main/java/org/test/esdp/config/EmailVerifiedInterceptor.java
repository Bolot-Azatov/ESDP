package org.test.esdp.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.test.esdp.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class EmailVerifiedInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return true;
        }

        boolean notVerified = userRepository.findByEmail(authentication.getName())
                .map(user -> !Boolean.TRUE.equals(user.getIsEmailVerified()))
                .orElse(false);

        if (notVerified) {
            response.sendRedirect(request.getContextPath() + "/verify-email");
            return false;
        }

        return true;
    }
}

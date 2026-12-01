package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.test.esdp.service.RateLimitService;

import java.io.IOException;
import java.time.Duration;
import java.util.Locale;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final Duration WINDOW = Duration.ofMinutes(15);

    private static final int EMAIL_LIMIT = 5;
    private static final int IP_LIMIT = 20;

    private final RateLimitService rateLimitService;

    public LoginRateLimitFilter(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return !("POST".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().equals(
                request.getContextPath() + "/login"
        ));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String emailKey = getEmailKey(request);
        String ipKey = getIpKey(request);

        long remainingSeconds = 0;

        if (rateLimitService.isBlocked(emailKey, EMAIL_LIMIT, WINDOW)) {
            remainingSeconds = rateLimitService.getRemainingSeconds(
                    emailKey, WINDOW
            );
        }

        if (rateLimitService.isBlocked(ipKey, IP_LIMIT, WINDOW)) {
            remainingSeconds = Math.max(
                    remainingSeconds,
                    rateLimitService.getRemainingSeconds(ipKey, WINDOW)
            );
        }

        if (remainingSeconds > 0) {

            request.setAttribute(
                    "rateLimitMinutes",
                    Math.max(1, (remainingSeconds + 59) / 60)
            );

            response.setStatus(429);

            response.setHeader(
                    "Retry-After",
                    String.valueOf(remainingSeconds)
            );

            request.getRequestDispatcher("/login-rate-limited")
                    .forward(request, response);

            return;
        }

        filterChain.doFilter(request, response);
    }

    public void recordFailure(HttpServletRequest request) {
        rateLimitService.recordAttempt(getEmailKey(request), WINDOW);
        rateLimitService.recordAttempt(getIpKey(request), WINDOW);
    }

    public void recordSuccess(HttpServletRequest request) {
        rateLimitService.reset(getEmailKey(request));
    }

    private String getEmailKey(HttpServletRequest request) {

        String email = request.getParameter("email");

        if (email == null) {
            email = "";
        }

        return "login:email:"
                + email.trim().toLowerCase(Locale.ROOT);
    }

    private String getIpKey(HttpServletRequest request) {
        return "login:ip:" + request.getRemoteAddr();
    }
}
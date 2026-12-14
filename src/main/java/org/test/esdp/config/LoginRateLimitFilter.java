package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;

import java.io.IOException;
import java.time.Duration;
import java.util.Locale;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final Duration WINDOW = Duration.ofMinutes(15);

    private static final int PAIR_LIMIT = 5;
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

        try {

            rateLimitService.acquireAll(
                    new RateLimitService.Rule(getPairKey(request), PAIR_LIMIT, WINDOW),
                    new RateLimitService.Rule(getIpKey(request), IP_LIMIT, WINDOW)
            );

        } catch (RateLimitExceededException ex) {

            request.setAttribute(
                    "rateLimitMinutes",
                    ex.getRemainingMinutes()
            );

            response.setStatus(429);

            response.setHeader(
                    "Retry-After",
                    String.valueOf(ex.getRemainingSeconds())
            );

            request.getRequestDispatcher("/login-rate-limited")
                    .forward(request, response);

            return;
        }

        filterChain.doFilter(request, response);
    }

    public void recordSuccess(HttpServletRequest request) {
        rateLimitService.reset(getPairKey(request));
        rateLimitService.release(getIpKey(request));
    }

    private String getPairKey(HttpServletRequest request) {
        return "login:pair:" + request.getRemoteAddr() + ":" + getEmail(request);
    }

    private String getEmail(HttpServletRequest request) {

        String email = request.getParameter("email");

        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String getIpKey(HttpServletRequest request) {
        return "login:ip:" + request.getRemoteAddr();
    }
}
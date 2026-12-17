package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.test.esdp.exception.RateLimitExceededException;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.util.RateLimitKeys;

import java.io.IOException;
import java.time.Duration;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final Duration WINDOW = Duration.ofMinutes(15);

    private static final int PAIR_LIMIT = 5;
    private static final int IP_LIMIT = 20;

    private final RateLimitService rateLimitService;
    private final boolean enabled;

    public LoginRateLimitFilter(RateLimitService rateLimitService) {
        this(rateLimitService, true);
    }

    public LoginRateLimitFilter(RateLimitService rateLimitService, boolean enabled) {
        this.rateLimitService = rateLimitService;
        this.enabled = enabled;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return !enabled || !("POST".equalsIgnoreCase(request.getMethod())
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
        return "login:pair:" + RateLimitKeys.clientIp(request.getRemoteAddr())
                + ":" + RateLimitKeys.emailFingerprint(request.getParameter("email"));
    }

    private String getIpKey(HttpServletRequest request) {
        return "login:ip:" + RateLimitKeys.clientIp(request.getRemoteAddr());
    }
}
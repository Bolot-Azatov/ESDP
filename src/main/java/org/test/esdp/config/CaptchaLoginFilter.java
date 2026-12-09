package org.test.esdp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.test.esdp.service.CaptchaService;

import java.io.IOException;

public class CaptchaLoginFilter extends OncePerRequestFilter {

    private final CaptchaService captchaService;

    public CaptchaLoginFilter(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().equals(request.getContextPath() + "/login"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (captchaService.rejects(request)) {
            response.sendRedirect(request.getContextPath() + "/login?captcha");
            return;
        }

        filterChain.doFilter(request, response);
    }
}

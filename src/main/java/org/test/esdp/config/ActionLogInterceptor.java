package org.test.esdp.config;

import org.test.esdp.util.LogMasks;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

/**
 * Пишет в лог одну строку на каждый POST-запрос: кто, метод, адрес и HTTP-статус ответа.
 * Не пишет параметры или произвольный URI с потенциальными email и токенами;
 * использует шаблон маршрута и маску пользователя.
 */
@Component
@Slf4j
public class ActionLogInterceptor implements HandlerInterceptor {

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        int status = ex == null ? response.getStatus() : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        Object route = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String safeRoute = route instanceof String ? (String) route : "<unknown-route>";
        log.info("Действие: {} {} {} -> {}", currentUser(), request.getMethod(), safeRoute, status);
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "гость";
        }
        return LogMasks.maskEmail(authentication.getName());
    }
}

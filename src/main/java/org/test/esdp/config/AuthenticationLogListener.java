package org.test.esdp.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.service.UserService;

/**
 * Вход и выход обрабатывает Spring Security до контроллеров, поэтому ActionLogInterceptor их не видит.
 * Здесь они пишутся в лог по событиям безопасности. Пароль в событиях не передаётся.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AuthenticationLogListener {

    private final UserService userService;
    private final LocaleResolver localeResolver;

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        log.info("Вход: {}", event.getAuthentication().getName());
        applyUserLanguage(event.getAuthentication().getName());
    }

    private void applyUserLanguage(String email) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)
                || attributes.getResponse() == null) {
            return;
        }
        User user = userService.getByEmail(email);
        localeResolver.setLocale(attributes.getRequest(), attributes.getResponse(),
                ContentLanguage.localeOf(user.getLanguage()));
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("Неудачный вход: {} ({})",
                event.getAuthentication().getName(), event.getException().getClass().getSimpleName());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("Выход: {}", event.getAuthentication().getName());
    }
}

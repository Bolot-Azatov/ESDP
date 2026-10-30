package org.test.esdp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Вход и выход обрабатывает Spring Security до контроллеров, поэтому ActionLogInterceptor их не видит.
 * Здесь они пишутся в лог по событиям безопасности. Пароль в событиях не передаётся.
 */
@Component
@Slf4j
public class AuthenticationLogListener {

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        log.info("Вход: {}", event.getAuthentication().getName());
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

package org.test.esdp.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.servlet.HandlerMapping;
import org.test.esdp.service.TelegramBotService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("requestMappingHandlerMapping") HandlerMapping handlerMapping
    ) throws Exception {

        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                "/",
                                "/css/**",
                                "/js/**",
                                "/certificates/verify/*",
                                "/images/**",
                                "/uploads/covers/**",
                                "/favicon.ico",
                                "/.well-known/**",
                                "/register",
                                "/login",
                                "/verify",
                                "/forgot-password",
                                "/reset-password",
                                "/contacts",
                                "/corporate-request",
                                "/about",
                                "/expert",
                                "/corporate",
                                "/legal/**",
                                "/courses",
                                "/courses/*",
                                "/products",
                                "/blog",
                                "/blog/*",
                                "/error",
                                TelegramBotService.WEBHOOK_PATH
                        ).permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/curator", "/curator/**").hasAnyRole("CURATOR", "ADMIN")
                        .requestMatchers("/cabinet", "/cabinet/**", "/learn/**").authenticated()
                        .anyRequest().authenticated()
                )
                .csrf(c -> c.ignoringRequestMatchers(TelegramBotService.WEBHOOK_PATH))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new NotFoundAwareEntryPoint(handlerMapping))
                )
                .formLogin(f -> f
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(l -> l
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .sessionManagement(sm -> sm
                        .maximumSessions(-1)
                        .sessionRegistry(sessionRegistry())
                        .expiredUrl("/login?expired")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
package org.test.esdp.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.servlet.HandlerMapping;
import org.test.esdp.service.CaptchaService;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.service.TelegramBotService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "script-src 'self' https://cdn.jsdelivr.net https://www.youtube.com https://challenges.cloudflare.com",
            "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com",
            "font-src 'self' data: https://fonts.gstatic.com https://cdn.jsdelivr.net",
            "img-src 'self' data: blob:",
            "frame-src https://www.youtube.com https://www.youtube-nocookie.com https://player.vimeo.com https://challenges.cloudflare.com",
            "connect-src 'self' https://cdn.jsdelivr.net",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self' https://t.me https://*.freedompay.kg https://*.freedompay.kz",
            "frame-ancestors 'self'"
    );

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("requestMappingHandlerMapping") HandlerMapping handlerMapping,
            RateLimitService rateLimitService,
            CaptchaService captchaService
    ) throws Exception {

        LoginRateLimitFilter loginRateLimitFilter = new LoginRateLimitFilter(rateLimitService);

        SavedRequestAwareAuthenticationSuccessHandler successHandler = new SavedRequestAwareAuthenticationSuccessHandler();
        successHandler.setDefaultTargetUrl("/");

        SimpleUrlAuthenticationFailureHandler failureHandler = new SimpleUrlAuthenticationFailureHandler("/login?error");

        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers(
                                "/payments/freedompay/**",
                                "/",
                                "/css/**",
                                "/js/**",
                                "/certificates/verify/*",
                                "/images/**",
                                "/uploads/covers/**",
                                "/uploads/content/**",
                                "/favicon.ico",
                                "/.well-known/**",
                                "/register",
                                "/login",
                                "/login-rate-limited",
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
                                "/products/*",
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
                .csrf(c -> c.ignoringRequestMatchers(TelegramBotService.WEBHOOK_PATH, "/payments/freedompay/result"))
                .headers(h -> h
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                        .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                )
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(new NotFoundAwareEntryPoint(handlerMapping))
                )
                .addFilterBefore(new CaptchaLoginFilter(captchaService), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(loginRateLimitFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(f -> f
                        .loginPage("/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            loginRateLimitFilter.recordSuccess(request);
                            successHandler.onAuthenticationSuccess(request, response, authentication);
                        })
                        .failureHandler(failureHandler)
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

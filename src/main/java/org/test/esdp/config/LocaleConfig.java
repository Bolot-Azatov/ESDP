package org.test.esdp.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.test.esdp.service.UserService;

import java.time.Duration;
import java.util.Locale;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class LocaleConfig implements WebMvcConfigurer {

    private static final Set<String> ALLOWED_LANGUAGES =
            Set.of("ky", "ru", "en");

    private final ObjectProvider<UserService> userService;

    @Bean
    public LocaleResolver localeResolver() {

        CookieLocaleResolver resolver =
                new CookieLocaleResolver("brain_ecology_lang");

        resolver.setDefaultLocale(Locale.forLanguageTag("ru"));
        resolver.setCookieMaxAge(Duration.ofDays(365));
        resolver.setCookiePath("/");

        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {

        LocaleChangeInterceptor interceptor =
                new LocaleChangeInterceptor() {

                    @Override
                    public boolean preHandle(
                            HttpServletRequest request,
                            HttpServletResponse response,
                            Object handler
                    ) throws ServletException {

                        String language = request.getParameter("lang");

                        if (language != null
                                && !ALLOWED_LANGUAGES.contains(language)) {
                            return true;
                        }

                        boolean proceed = super.preHandle(request, response, handler);

                        if (language != null
                                && "GET".equalsIgnoreCase(request.getMethod())) {
                            saveUserLanguage(language);
                        }

                        return proceed;
                    }
                };

        interceptor.setParamName("lang");
        interceptor.setHttpMethods("GET");
        interceptor.setIgnoreInvalidLocale(true);

        return interceptor;
    }

    private void saveUserLanguage(String language) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        userService.getObject().updateLanguage(authentication.getName(), language);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(localeChangeInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**"
                );
    }

    @Bean
    public MessageSource messageSource() {

        ReloadableResourceBundleMessageSource source =
                new ReloadableResourceBundleMessageSource();

        source.setBasenames(
                "classpath:messages/common",
                "classpath:messages/public",
                "classpath:messages/auth",
                "classpath:messages/cabinet",
                "classpath:messages/curator",
                "classpath:messages/admin"
        );

        source.setDefaultEncoding("UTF-8");
        source.setFallbackToSystemLocale(false);

        return source;
    }

    @Bean
    public MessageSourceAccessor messages(MessageSource messageSource) {
        return new MessageSourceAccessor(messageSource);
    }
}

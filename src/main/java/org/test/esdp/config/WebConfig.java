package org.test.esdp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.freemarker.autoconfigure.FreeMarkerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.freemarker.FreeMarkerViewResolver;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final EmailVerifiedInterceptor emailVerifiedInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(emailVerifiedInterceptor)
                .addPathPatterns("/cabinet/**", "/learn/**", "/materials/**", "/curator/**", "/admin/**",
                        "/products/*/buy", "/courses/*/buy", "/orders", "/orders/**");
    }

    // Страницы рендерит BufferedFreeMarkerView (SCRUM-612), остальные настройки берутся из spring.freemarker.*
    @Bean
    public FreeMarkerViewResolver freeMarkerViewResolver(FreeMarkerProperties properties) {
        FreeMarkerViewResolver resolver = new FreeMarkerViewResolver();
        properties.applyToMvcViewResolver(resolver);
        resolver.setViewClass(BufferedFreeMarkerView.class);
        return resolver;
    }
}

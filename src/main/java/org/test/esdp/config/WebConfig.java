package org.test.esdp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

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
}

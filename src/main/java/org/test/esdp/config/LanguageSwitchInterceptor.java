package org.test.esdp.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.test.esdp.model.ContentLanguage;

public class LanguageSwitchInterceptor extends LocaleChangeInterceptor {

    public LanguageSwitchInterceptor() {
        setParamName("lang");
        setHttpMethods("GET");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws ServletException {
        if (ContentLanguage.of(request.getParameter(getParamName())).isEmpty()) {
            return true;
        }
        return super.preHandle(request, response, handler);
    }
}

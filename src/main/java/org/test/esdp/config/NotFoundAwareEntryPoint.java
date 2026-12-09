package org.test.esdp.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;

public class NotFoundAwareEntryPoint implements AuthenticationEntryPoint {

    private final HandlerMapping handlerMapping;
    private final AuthenticationEntryPoint loginEntryPoint = new LoginUrlAuthenticationEntryPoint("/login");
    private final RequestCache requestCache = new HttpSessionRequestCache();

    public NotFoundAwareEntryPoint(HandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {

        if (!hasHandler(request)) {
            requestCache.removeRequest(request, response);
            response.sendError(HttpStatus.NOT_FOUND.value());
            return;
        }

        loginEntryPoint.commence(request, response, authException);
    }

    private boolean hasHandler(HttpServletRequest request) {
        try {
            return handlerMapping.getHandler(request) != null;
        } catch (Exception e) {
            return true;
        }
    }
}

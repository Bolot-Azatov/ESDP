package org.test.esdp.service;

import jakarta.servlet.http.HttpServletRequest;

public interface CaptchaService {

    String TOKEN_PARAM = "cf-turnstile-response";

    boolean isEnabled();

    String getSiteKey();

    boolean rejects(HttpServletRequest request);
}

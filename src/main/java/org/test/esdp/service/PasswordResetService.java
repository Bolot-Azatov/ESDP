package org.test.esdp.service;

public interface PasswordResetService {

    /** Returns true if CAPTCHA rejects the request. The rate limit is checked first. */
    boolean requestResetWithCaptcha(String email, String clientIp, java.util.function.BooleanSupplier captchaRejects);

    void requestReset(String email, String clientIp);

    boolean isValid(String token);

    void resetPassword(String token, String newPassword);
}
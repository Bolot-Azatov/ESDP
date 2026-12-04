package org.test.esdp.service;

public interface PasswordResetService {

    void requestReset(String email, String clientIp);

    boolean isValid(String token);

    void resetPassword(String token, String newPassword);
}
package org.test.esdp.service;

public interface PasswordResetService {

    void requestReset(String email);

    boolean isValid(String token);
}
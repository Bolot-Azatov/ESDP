package org.test.esdp.service;

import org.test.esdp.model.User;

public interface EmailVerificationService {

    void sendVerification(User user);
    void verifyToken(String token);
    void resend(User user);
}

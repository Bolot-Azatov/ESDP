package org.test.esdp.service;

import org.test.esdp.model.User;

public interface EmailVerificationService {

    boolean sendVerification(User user);
    boolean verifyToken(String token);
    boolean resend(User user);
}

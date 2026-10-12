package org.test.esdp.service;

import org.test.esdp.dto.RegisterForm;
import org.test.esdp.model.User;

public interface UserService {

    public User register(RegisterForm registerForm);

    User getByEmail(String email);
}

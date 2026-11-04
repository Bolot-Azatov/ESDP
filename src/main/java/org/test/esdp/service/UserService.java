package org.test.esdp.service;

import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.ChangePasswordForm;
import org.test.esdp.dto.ProfileForm;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.model.User;

import java.util.List;

public interface UserService {

    public User register(RegisterForm registerForm);

    User getByEmail(String email);

    @Transactional
    void updateProfile(String email, ProfileForm form);

    @Transactional
    void changePassword(String email, ChangePasswordForm form);

    void updateLanguage(String email, String language);

    List<User> findCurators();

    User getById(Long id);

    List<User> findAllForDashboard();
}

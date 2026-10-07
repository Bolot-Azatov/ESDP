package org.test.esdp.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.model.User;
import org.test.esdp.service.UserService;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(RegisterForm registerForm) {
        if(!registerForm.getPassword().equals(registerForm.getConfirmPassword())){
            throw new PasswordMismatchException("Введенные пароли не совпадают, повторите попытку");
        }
    }

    private User fromDtoToEntity(RegisterForm registerForm) {
        return new User(
          registerForm.getEmail().trim().toLowerCase(),
          passwordEncoder.encode(registerForm.getPassword()),
          registerForm.getName(),
          registerForm.getLastName(),
          "phone",
          "avatarUrl",
          User.Role.STUDENT,
          true,
           true
        );
    }
}

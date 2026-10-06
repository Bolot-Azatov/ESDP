package org.test.esdp.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.exception.EmailAlreadyExistsException;
import org.test.esdp.exception.PasswordMismatchException;
import org.test.esdp.model.User;
import org.test.esdp.service.UserService;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    public UserServiceImpl(@Lazy PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    private final PasswordEncoder passwordEncoder;
//    private final UserRepository userRepository; добавить, когда Нурболот закончит свои тикеты

    @Transactional
    public void register(RegisterForm registerForm) {
        if(!registerForm.getPassword().equals(registerForm.getConfirmPassword())){
            throw new PasswordMismatchException("Введенные пароли не совпадают, повторите попытку");
        }
//        if(userRepository.existsByEmail(registerForm.getEmail().trim().toLowerCase())) {
//            throw new EmailAlreadyExistsException("Пользователь с такой почтой уже существует");
//        }

//        return userRepository.save(fromDtoToEntity(registerForm));
    }

    //в будущем дто RegisterForm расширить, и убрать здешний хардкод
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

    //временное объявление бина, впоследствии удалить
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

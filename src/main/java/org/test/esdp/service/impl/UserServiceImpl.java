package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test.esdp.dto.RegisterForm;
import org.test.esdp.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;
//    private final UserRepository userRepository; добавить, когда Нурболот закончит свои тикеты

    public void register(RegisterForm registerForm) {

    }

    //временное объявление бина, впоследствии удалить
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

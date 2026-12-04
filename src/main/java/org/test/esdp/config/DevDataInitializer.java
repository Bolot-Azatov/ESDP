package org.test.esdp.config;

import org.test.esdp.util.LogMasks;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataInitializer implements CommandLineRunner {

    private static final String TEST_PASSWORD = "test12345";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfMissing("student@test.local", "Тест", "Ученик", User.Role.STUDENT);
        createIfMissing("curator@test.local", "Тест", "Куратор", User.Role.CURATOR);
    }

    private void createIfMissing(String email, String firstName, String lastName, User.Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(TEST_PASSWORD))
                .role(role)
                .isEmailVerified(true)
                .build();

        userRepository.save(user);
        log.info("Dev test account created: {} ({})", LogMasks.maskEmail(email), role);
    }
}


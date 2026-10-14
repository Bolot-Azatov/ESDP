package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.PasswordResetToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.PasswordResetTokenRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.PasswordResetService;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    @Transactional
    public void requestReset(String email) {
        String cleanEmail = email.trim().toLowerCase();

        Optional<User> optionalUser = userRepository.findByEmail(cleanEmail);
        if (optionalUser.isEmpty()) {
            log.info("Запрос сброса пароля для несуществующего email: {}", cleanEmail);
            return;
        }

        User user = optionalUser.get();

        tokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(expiresAt)
                .build();

        tokenRepository.save(resetToken);
        log.info("Создан токен сброса пароля для пользователя {}", user.getEmail());

        String link = baseUrl + "/reset-password?token=" + token;
        String subject = "Восстановление пароля Brain Ecology";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Чтобы задать новый пароль, перейдите по ссылке:\n" +
                        "%s\n\n" +
                        "Ссылка действует 1 час. Если вы не запрашивали сброс, просто проигнорируйте письмо.",
                user.getFirstName(),
                link
        );

        try {
            emailService.send(user.getEmail(), subject, text);
        } catch (MailException e) {
            log.error("Не удалось отправить письмо для сброса пароля на адрес: {}", user.getEmail(), e);
        }
    }

    @Override
    public boolean isValid(String token) {
        Optional<PasswordResetToken> optionalToken = tokenRepository.findByToken(token);
        if (optionalToken.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = optionalToken.get();
        if (resetToken.isExpired()) {
            return false;
        }

        return true;
    }
}

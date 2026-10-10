package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.test.esdp.model.EmailVerificationToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.EmailVerificationTokenRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.EmailVerificationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public void sendVerification(User user) {

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
        EmailVerificationToken eToken = EmailVerificationToken.builder()
                .token(token)
                .user(user)
                .expiresAt(expiresAt)
                .build();

        tokenRepository.save(eToken);
        log.info("Сгенерирован токен подтверждения для пользователя {}: {}", user.getEmail(), token);

        String link = baseUrl + "/verify?token=" + token;
        String subject = "Подтвердите почту на сайте BrainEcology";
        String text = String.format(
                "Здравствуйте, %s!\n\n" + "Для подтверждения регистрации на платформе Brain Ecology перейдите по ссылке:\n" +
                        "%s\n\n" +
                        "Ссылка действует 24 часа.",
                user.getFirstName(),
                link
        );

        try {
            emailService.send(user.getEmail(), subject, text);
        } catch (MailException e) {
            log.error("Не удалось отправить письмо подтверждения на адрес: {}", user.getEmail(), e);
        }
    }
}

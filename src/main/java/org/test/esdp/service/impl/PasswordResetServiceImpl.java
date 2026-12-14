package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.PasswordResetToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.PasswordResetTokenRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.PasswordResetService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.service.UserSessionService;
import org.test.esdp.util.RateLimitKeys;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import org.test.esdp.service.RateLimitService;
import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;
    private final UserSessionService userSessionService;
    private final RateLimitService rateLimitService;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    @Transactional
    public void requestReset(String email, String clientIp) {
        checkRequestRateLimit(email, clientIp);
        issueResetEmail(email.trim().toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional
    public boolean requestResetWithCaptcha(String email, String clientIp, BooleanSupplier captchaRejects) {
        checkRequestRateLimit(email, clientIp);
        if (captchaRejects.getAsBoolean()) {
            return true;
        }
        issueResetEmail(email.trim().toLowerCase(Locale.ROOT));
        return false;
    }

    private void checkRequestRateLimit(String email, String clientIp) {
        String ip = RateLimitKeys.clientIp(clientIp);
        String pair = "forgot-password:pair:" + ip + ":" + RateLimitKeys.emailFingerprint(email);
        rateLimitService.acquireAll(
                new RateLimitService.Rule(pair + ":minute", 1, Duration.ofMinutes(1)),
                new RateLimitService.Rule(pair + ":hour", 5, Duration.ofHours(1)),
                new RateLimitService.Rule("forgot-password:ip:" + ip, 20, Duration.ofHours(1))
        );
    }

    private void issueResetEmail(String cleanEmail) {
        Optional<User> optionalUser = userRepository.findByEmail(cleanEmail);

        if (optionalUser.isEmpty()) {
            log.info("Запрос сброса пароля: учётная запись не найдена");
            return;
        }

        User user = optionalUser.get();

        tokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now(clock).plusHours(1);
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(expiresAt)
                .build();

        tokenRepository.save(resetToken);

        log.info("Создан токен сброса пароля для пользователя id={}", user.getId());

        String link = baseUrl + "/reset-password?token=" + token;

        Locale locale = ContentLanguage.localeOf(user.getLanguage());

        String subject = messageSource.getMessage(
                "mail.reset.subject",
                null,
                locale
        );

        String text = messageSource.getMessage(
                "mail.reset.text",
                new Object[]{user.getFirstName(), link},
                locale
        );

        events.publishEvent(new ResetMail(user.getId(), user.getEmail(), subject, text));
    }

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void sendResetMail(ResetMail mail) {
        try {
            emailService.send(mail.to(), mail.subject(), mail.text());
        } catch (MailException e) {
            log.error(
                    "Не удалось отправить письмо для сброса пароля пользователю id={} (тип ошибки: {})",
                    mail.userId(),
                    e.getClass().getSimpleName()
            );
        }
    }

    @Override
    public boolean isValid(String token) {
        Optional<PasswordResetToken> optionalToken = tokenRepository.findByToken(token);

        if (optionalToken.isEmpty()) {
            return false;
        }

        PasswordResetToken resetToken = optionalToken.get();
        if (resetToken.isExpired(LocalDateTime.now(clock))) {
            return false;
        }

        return true;
    }

    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public void resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> optionalToken = tokenRepository.findByToken(token);
        if (optionalToken.isEmpty()) {
            throw new InvalidTokenException("Токен не найден");
        }

        PasswordResetToken resetToken = optionalToken.get();
        if (resetToken.isExpired(LocalDateTime.now(clock))) {
            tokenRepository.delete(resetToken);
            throw new InvalidTokenException("Срок действия токена истёк");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setIsEmailVerified(true);
        userRepository.save(user);

        tokenRepository.deleteByUser(user);
        userSessionService.expireAllSessions(user);
        log.info("Пароль пользователя id={} успешно изменён", user.getId());
    }

    public record ResetMail(Long userId, String to, String subject, String text) {
    }
}

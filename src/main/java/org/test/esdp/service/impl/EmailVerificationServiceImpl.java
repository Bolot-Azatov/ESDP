package org.test.esdp.service.impl;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.exception.ResendTooSoonException;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.EmailVerificationToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.EmailVerificationTokenRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.EmailVerificationService;
import org.test.esdp.service.UserService;
import org.test.esdp.util.LogMasks;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private static final long TOKEN_LIFETIME_HOURS = 24;
    private static final long RESEND_COOLDOWN_SECONDS = 60;

    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final MessageSource messageSource;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public boolean sendVerification(User user) {

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(TOKEN_LIFETIME_HOURS);
        EmailVerificationToken eToken = EmailVerificationToken.builder()
                .token(token)
                .user(user)
                .expiresAt(expiresAt)
                .build();

        tokenRepository.save(eToken);
        log.info("Сгенерирован токен подтверждения для пользователя {}: {}", user.getEmail(), LogMasks.maskToken(token));

        String link = baseUrl + "/verify?token=" + token;
        Locale locale = ContentLanguage.localeOf(user.getLanguage());
        String subject = messageSource.getMessage("mail.verify.subject", null, locale);
        String text = messageSource.getMessage("mail.verify.text",
                new Object[]{user.getFirstName(), link}, locale);

        try {
            emailService.send(user.getEmail(), subject, text);
            return true;
        } catch (MailException e) {
            log.error("Не удалось отправить письмо подтверждения на адрес: {}", user.getEmail(), e);
            return false;
        }
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    @Override
    public void verifyToken(String token) {
        EmailVerificationToken eToken = tokenRepository.findByToken(token).orElseThrow(
                () -> new InvalidTokenException("Токен не найден")
        );

        if(eToken.isExpired()) {
            tokenRepository.delete(eToken);
            throw new InvalidTokenException("Срок годности токена истек");
        }

        User user = eToken.getUser();
        user.setIsEmailVerified(true);
        userRepository.save(user);
        tokenRepository.delete(eToken);
        log.info("Email пользователя {} успешно подтвержден", user.getEmail());
    }

    @Transactional
    @Override
    public boolean resend(User user) {
        if (Boolean.TRUE.equals(user.getIsEmailVerified())) {
            log.info("Email пользователя {} уже подтвержден, повторное письмо не отправляется", user.getEmail());
            return false;
        }

        tokenRepository.findFirstByUserOrderByExpiresAtDesc(user).ifPresent(lastToken -> {
            LocalDateTime sentAt = lastToken.getExpiresAt().minusHours(TOKEN_LIFETIME_HOURS);
            long secondsLeft = RESEND_COOLDOWN_SECONDS - Duration.between(sentAt, LocalDateTime.now()).getSeconds();
            if (secondsLeft > 0) {
                throw new ResendTooSoonException(secondsLeft);
            }
        });

        tokenRepository.deleteByUser(user);
        return sendVerification(user);
    }
}
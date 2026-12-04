package org.test.esdp.service.impl;

import org.springframework.context.MessageSource;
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
import org.test.esdp.util.LogMasks;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static java.time.LocalDateTime.now;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private static final long TOKEN_LIFETIME_HOURS = 24;
    private static final long RESEND_BASE_COOLDOWN_SECONDS = 60;
    private static final long RESEND_MAX_COOLDOWN_SECONDS = 3600;
    private static final DateTimeFormatter EXPIRES_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final Clock clock;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public boolean sendVerification(User user) {
        LocalDateTime now = now(clock);
        EmailVerificationToken token = EmailVerificationToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(now.plusHours(TOKEN_LIFETIME_HOURS))
                .build();

        tokenRepository.save(token);
        log.info("Сгенерирован токен подтверждения для пользователя id={}: {}", user.getId(), LogMasks.maskToken(token.getToken()));
        return sendLetter(user, token);
    }

    @Transactional(noRollbackFor = InvalidTokenException.class)
    @Override
    public boolean verifyToken(String token) {
        LocalDateTime now = LocalDateTime.now(clock);
        EmailVerificationToken eToken = tokenRepository.findByToken(token).orElseThrow(
                () -> new InvalidTokenException("Токен не найден")
        );

        User user = eToken.getUser();
        if (Boolean.TRUE.equals(user.getIsEmailVerified())) {
            log.info("Email пользователя id={} уже подтвержден, повторный переход по ссылке", user.getId());
            return false;
        }

        if(eToken.isExpired(now)) {
            tokenRepository.delete(eToken);
            throw new InvalidTokenException("Срок годности токена истек");
        }

        user.setIsEmailVerified(true);
        userRepository.save(user);
        log.info("Email пользователя id={} успешно подтвержден", user.getId());
        return true;
    }

    @Transactional
    @Override
    public boolean resend(User user) {
        LocalDateTime now = LocalDateTime.now(clock);
        if (Boolean.TRUE.equals(user.getIsEmailVerified())) {
            log.info("Email пользователя id={} уже подтвержден, повторное письмо не отправляется", user.getId());
            return false;
        }

        Optional<EmailVerificationToken> lastToken = tokenRepository.findFirstByUserOrderByExpiresAtDesc(user);
        lastToken.ifPresent(token -> {
            LocalDateTime sentAt = token.getExpiresAt().minusHours(TOKEN_LIFETIME_HOURS);
            long secondsLeft = cooldownSeconds(token.getSendCount()) - Duration.between(sentAt, now).getSeconds();
            if (secondsLeft > 0) {
                throw new ResendTooSoonException(secondsLeft);
            }
        });

        if (lastToken.isEmpty() || lastToken.get().isExpired(now)) {
            tokenRepository.deleteByUser(user);
            return sendVerification(user);
        }

        EmailVerificationToken token = lastToken.get();
        token.setExpiresAt(now.plusHours(TOKEN_LIFETIME_HOURS));
        token.setSendCount(token.getSendCount() + 1);
        tokenRepository.save(token);
        log.info("Повторно отправлен действующий токен пользователю id={}: {}", user.getId(), LogMasks.maskToken(token.getToken()));
        return sendLetter(user, token);
    }

    static long cooldownSeconds(int sendCount) {
        int doublings = Math.min(Math.max(sendCount - 1, 0), 6);
        return Math.min(RESEND_BASE_COOLDOWN_SECONDS << doublings, RESEND_MAX_COOLDOWN_SECONDS);
    }

    private boolean sendLetter(User user, EmailVerificationToken token) {
        String link = baseUrl + "/verify?token=" + token.getToken();
        Locale locale = ContentLanguage.localeOf(user.getLanguage());
        String subject = messageSource.getMessage("mail.verify.subject", null, locale);
        String text = messageSource.getMessage("mail.verify.text",
                new Object[]{user.getFirstName(), link, token.getExpiresAt().format(EXPIRES_FORMAT)}, locale);

        try {
            emailService.send(user.getEmail(), subject, text);
            return true;
        } catch (MailException e) {
            log.error("Не удалось отправить письмо подтверждения пользователю id={} (тип ошибки: {})",
                    user.getId(), e.getClass().getSimpleName());
            return false;
        }
    }
}

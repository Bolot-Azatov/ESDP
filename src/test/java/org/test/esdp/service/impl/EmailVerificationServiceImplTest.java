package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.exception.ResendTooSoonException;
import org.test.esdp.model.EmailVerificationToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.EmailVerificationTokenRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmailVerificationServiceImplTest {

    private static final DateTimeFormatter EXPIRES_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Mock
    private EmailVerificationTokenRepository tokenRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MessageSource messageSource;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private EmailVerificationServiceImpl verificationService;

    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(verificationService, "baseUrl", "http://localhost:8080");
        when(messageSource.getMessage(eq("mail.verify.subject"), any(), any(Locale.class))).thenReturn("subject");
        when(messageSource.getMessage(eq("mail.verify.text"), any(), any(Locale.class)))
                .thenAnswer(call -> {
                    Object[] args = call.getArgument(1, Object[].class);
                    return args[1] + "|" + args[2];
                });

        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        user.setFirstName("Айгерим");
        user.setIsEmailVerified(false);
    }

    @Test
    void resendKeepsValidTokenAndRenewsItsExpiry() {
        LocalDateTime now = LocalDateTime.now(clock);
        EmailVerificationToken current = token("11111111-1111-1111-1111-111111111111", now.plusHours(20));
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(current));

        assertTrue(verificationService.resend(user));

        verify(tokenRepository, never()).deleteByUser(any());
        verify(tokenRepository).save(current);
        assertEquals("11111111-1111-1111-1111-111111111111", current.getToken());
        assertEquals(now.plusHours(24), current.getExpiresAt());
        assertEquals(2, current.getSendCount());
        verify(emailService).send("student@test.local", "subject",
                "http://localhost:8080/verify?token=11111111-1111-1111-1111-111111111111|"
                        + current.getExpiresAt().format(EXPIRES_FORMAT));
    }

    @Test
    void cooldownDoublesWithEachLetterUpToOneHour() {
        assertEquals(60, EmailVerificationServiceImpl.cooldownSeconds(1));
        assertEquals(120, EmailVerificationServiceImpl.cooldownSeconds(2));
        assertEquals(240, EmailVerificationServiceImpl.cooldownSeconds(3));
        assertEquals(1920, EmailVerificationServiceImpl.cooldownSeconds(6));
        assertEquals(3600, EmailVerificationServiceImpl.cooldownSeconds(7));
        assertEquals(3600, EmailVerificationServiceImpl.cooldownSeconds(100));
    }

    @Test
    void secondResendWaitsLongerThanFirst() {
        EmailVerificationToken current = sentSecondsAgo(90, 2);
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(current));

        ResendTooSoonException e = assertThrows(ResendTooSoonException.class, () -> verificationService.resend(user));

        assertTrue(e.getSecondsLeft() > 25 && e.getSecondsLeft() <= 30);
        verify(emailService, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void resendAfterLongerCooldownSendsAndRaisesCounter() {
        EmailVerificationToken current = sentSecondsAgo(125, 2);
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(current));

        assertTrue(verificationService.resend(user));

        assertEquals(3, current.getSendCount());
        verify(emailService).send(anyString(), anyString(), anyString());
    }

    @Test
    void cooldownStopsGrowingAtOneHour() {
        EmailVerificationToken current = sentSecondsAgo(59 * 60, 10);
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(current));

        ResendTooSoonException e = assertThrows(ResendTooSoonException.class, () -> verificationService.resend(user));
        assertTrue(e.getSecondsLeft() <= 60);

        EmailVerificationToken later = sentSecondsAgo(61 * 60, 10);
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(later));

        assertTrue(verificationService.resend(user));
    }

    @Test
    void resendReplacesExpiredTokenWithNewOne() {
        LocalDateTime now = LocalDateTime.now(clock);
        EmailVerificationToken expired = token("22222222-2222-2222-2222-222222222222", now.minusHours(1));
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(expired));

        assertTrue(verificationService.resend(user));

        verify(tokenRepository).deleteByUser(user);
        ArgumentCaptor<EmailVerificationToken> saved = ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).save(saved.capture());
        EmailVerificationToken fresh = saved.getValue();
        assertNotEquals(expired.getToken(), fresh.getToken());
        assertSame(user, fresh.getUser());
        assertEquals(now.plusHours(24), fresh.getExpiresAt());
        assertEquals(1, fresh.getSendCount());
        verify(emailService).send("student@test.local", "subject",
                "http://localhost:8080/verify?token=" + fresh.getToken() + "|"
                        + fresh.getExpiresAt().format(EXPIRES_FORMAT));
    }

    @Test
    void resendRightAfterPreviousLetterIsRejected() {
        EmailVerificationToken justSent = token("33333333-3333-3333-3333-333333333333",
                LocalDateTime.now(clock).plusHours(24).minusSeconds(10));
        when(tokenRepository.findFirstByUserOrderByExpiresAtDesc(user)).thenReturn(Optional.of(justSent));

        assertThrows(ResendTooSoonException.class, () -> verificationService.resend(user));

        verify(tokenRepository, never()).save(any());
        verify(tokenRepository, never()).deleteByUser(any());
        verify(emailService, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void verifyConfirmsEmailAndKeepsTokenForRepeatedClick() {
        EmailVerificationToken current = token("44444444-4444-4444-4444-444444444444",
                LocalDateTime.now(clock).plusHours(20));
        when(tokenRepository.findByToken(current.getToken())).thenReturn(Optional.of(current));

        assertTrue(verificationService.verifyToken(current.getToken()));
        assertTrue(user.getIsEmailVerified());
        verify(userRepository).save(user);
        verify(tokenRepository, never()).delete(any());

        assertFalse(verificationService.verifyToken(current.getToken()));
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void repeatedClickOnExpiredLinkStillReportsVerifiedEmail() {
        user.setIsEmailVerified(true);
        EmailVerificationToken old = token("55555555-5555-5555-5555-555555555555",
                LocalDateTime.now(clock).minusDays(3));
        when(tokenRepository.findByToken(old.getToken())).thenReturn(Optional.of(old));

        assertFalse(verificationService.verifyToken(old.getToken()));
        verify(tokenRepository, never()).delete(any());
    }

    @Test
    void expiredLinkOfUnverifiedUserIsRejected() {
        EmailVerificationToken old = token("66666666-6666-6666-6666-666666666666",
                LocalDateTime.now(clock).minusHours(1));
        when(tokenRepository.findByToken(old.getToken())).thenReturn(Optional.of(old));

        assertThrows(InvalidTokenException.class, () -> verificationService.verifyToken(old.getToken()));
        verify(tokenRepository).delete(old);
        assertFalse(user.getIsEmailVerified());
    }

    private EmailVerificationToken sentSecondsAgo(long seconds, int sendCount) {
        EmailVerificationToken token = token("77777777-7777-7777-7777-777777777777",
                LocalDateTime.now(clock).plusHours(24).minusSeconds(seconds));
        token.setSendCount(sendCount);
        return token;
    }

    private EmailVerificationToken token(String value, LocalDateTime expiresAt) {
        return EmailVerificationToken.builder()
                .id(5L)
                .token(value)
                .user(user)
                .expiresAt(expiresAt)
                .build();
    }
}
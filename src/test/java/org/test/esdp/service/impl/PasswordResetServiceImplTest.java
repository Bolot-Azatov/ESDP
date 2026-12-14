package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailSendException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.exception.InvalidTokenException;
import org.test.esdp.model.PasswordResetToken;
import org.test.esdp.model.User;
import org.test.esdp.repository.PasswordResetTokenRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.EmailService;
import org.test.esdp.service.UserSessionService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.test.esdp.service.RateLimitService;
import org.test.esdp.exception.RateLimitExceededException;
import org.mockito.Spy;

import static org.mockito.Mockito.times;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PasswordResetServiceImplTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private MessageSource messageSource;
    @Mock
    private UserSessionService userSessionService;
    @Mock
    private ApplicationEventPublisher events;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-11-30T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @Spy
    private RateLimitService rateLimitService = new RateLimitServiceImpl();

    @InjectMocks
    private PasswordResetServiceImpl resetService;

    private User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(resetService, "baseUrl", "http://localhost:8080");
        doAnswer(call -> {
            resetService.sendResetMail(call.getArgument(0, PasswordResetServiceImpl.ResetMail.class));
            return null;
        }).when(events).publishEvent(any(Object.class));
        when(messageSource.getMessage(eq("mail.reset.subject"), any(), any(Locale.class)))
                .thenAnswer(call -> "subject-" + call.getArgument(2, Locale.class).getLanguage());
        when(messageSource.getMessage(eq("mail.reset.text"), any(), any(Locale.class)))
                .thenAnswer(call -> {
                    Object[] args = call.getArgument(1, Object[].class);
                    return args[0] + "|" + args[1];
                });

        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        user.setFirstName("Айгерим");
        user.setLanguage("ky");
        user.setPassword("old-hash");
        user.setIsEmailVerified(false);
    }

    @Test
    void unknownEmailGivesNoErrorAndNoLetter() {
        when(userRepository.findByEmail("nobody@test.local")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> resetService.requestReset("  Nobody@Test.Local ", "192.0.2.10"));

        verify(tokenRepository, never()).deleteByUser(any());
        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void requestRemovesOldTokensAndSendsOneHourLinkInUserLanguage() {
        when(userRepository.findByEmail("student@test.local")).thenReturn(Optional.of(user));

        resetService.requestReset(" Student@Test.Local", "192.0.2.10");

        InOrder order = inOrder(tokenRepository);
        order.verify(tokenRepository).deleteByUser(user);
        ArgumentCaptor<PasswordResetToken> saved = ArgumentCaptor.forClass(PasswordResetToken.class);
        order.verify(tokenRepository).save(saved.capture());

        PasswordResetToken token = saved.getValue();
        assertSame(user, token.getUser());
        assertEquals(LocalDateTime.now(clock).plusHours(1), token.getExpiresAt());
        verify(emailService).send("student@test.local", "subject-ky",
                "Айгерим|http://localhost:8080/reset-password?token=" + token.getToken());
    }

    @Test
    void letterIsNotSentInsideRequestButHandedToBackgroundAfterCommit() {
        when(userRepository.findByEmail("student@test.local")).thenReturn(Optional.of(user));
        reset(events);

        resetService.requestReset("student@test.local", "192.0.2.10");

        verify(emailService, never()).send(anyString(), anyString(), anyString());
        ArgumentCaptor<PasswordResetServiceImpl.ResetMail> mail =
                ArgumentCaptor.forClass(PasswordResetServiceImpl.ResetMail.class);
        verify(events).publishEvent(mail.capture());
        assertEquals(1L, mail.getValue().userId());
        assertEquals("student@test.local", mail.getValue().to());
        assertEquals("subject-ky", mail.getValue().subject());
    }

    @Test
    void unknownEmailPublishesNoLetter() {
        when(userRepository.findByEmail("nobody@test.local")).thenReturn(Optional.empty());

        resetService.requestReset("nobody@test.local", "192.0.2.10");

        verify(events, never()).publishEvent(any(Object.class));
    }

    @Test
    void mailErrorDoesNotBreakRequest() {
        when(userRepository.findByEmail("student@test.local")).thenReturn(Optional.of(user));
        doThrow(new MailSendException("smtp is down"))
                .when(emailService).send(anyString(), anyString(), anyString());

        assertDoesNotThrow(() -> resetService.requestReset("student@test.local", "192.0.2.10"));

        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    void unknownTokenIsNotValid() {
        when(tokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        assertFalse(resetService.isValid("missing"));
    }

    @Test
    void expiredTokenIsNotValid() {
        PasswordResetToken expired = token("expired", LocalDateTime.now(clock).minusMinutes(1));
        when(tokenRepository.findByToken("expired")).thenReturn(Optional.of(expired));

        assertFalse(resetService.isValid("expired"));
    }

    @Test
    void freshTokenIsValid() {
        PasswordResetToken fresh = token("fresh", LocalDateTime.now(clock).plusMinutes(30));
        when(tokenRepository.findByToken("fresh")).thenReturn(Optional.of(fresh));

        assertTrue(resetService.isValid("fresh"));
    }

    @Test
    void resetWithUnknownTokenIsRejected() {
        when(tokenRepository.findByToken("missing")).thenReturn(Optional.empty());

        assertThrows(InvalidTokenException.class, () -> resetService.resetPassword("missing", "newpass12"));

        verify(userRepository, never()).save(any());
        verifyNoInteractions(userSessionService);
    }

    @Test
    void resetWithExpiredTokenIsRejectedAndTokenRemoved() {
        PasswordResetToken expired = token("expired", LocalDateTime.now(clock).minusMinutes(1));
        when(tokenRepository.findByToken("expired")).thenReturn(Optional.of(expired));

        assertThrows(InvalidTokenException.class, () -> resetService.resetPassword("expired", "newpass12"));

        verify(tokenRepository).delete(expired);
        verify(userRepository, never()).save(any());
        verifyNoInteractions(userSessionService);
        assertEquals("old-hash", user.getPassword());
    }

    @Test
    void resetEncodesPasswordConfirmsEmailRemovesTokensAndExpiresSessions() {
        PasswordResetToken fresh = token("fresh", LocalDateTime.now(clock).plusMinutes(30));
        when(tokenRepository.findByToken("fresh")).thenReturn(Optional.of(fresh));
        when(passwordEncoder.encode("newpass12")).thenReturn("new-hash");

        resetService.resetPassword("fresh", "newpass12");

        assertEquals("new-hash", user.getPassword());
        assertTrue(user.getIsEmailVerified());
        verify(userRepository).save(user);
        verify(tokenRepository).deleteByUser(user);
        verify(userSessionService).expireAllSessions(user);
    }

    @Test
    void resetLinkCannotBeUsedTwice() {
        Map<String, PasswordResetToken> stored = new HashMap<>();
        stored.put("fresh", token("fresh", LocalDateTime.now(clock).plusMinutes(30)));
        when(tokenRepository.findByToken(anyString()))
                .thenAnswer(call -> Optional.ofNullable(stored.get(call.getArgument(0, String.class))));
        doAnswer(call -> {
            User owner = call.getArgument(0, User.class);
            stored.values().removeIf(token -> token.getUser() == owner);
            return null;
        }).when(tokenRepository).deleteByUser(any(User.class));
        when(passwordEncoder.encode(anyString())).thenReturn("new-hash");

        resetService.resetPassword("fresh", "newpass12");

        assertFalse(resetService.isValid("fresh"));
        assertThrows(InvalidTokenException.class, () -> resetService.resetPassword("fresh", "another12"));
    }

    @Test
    void repeatedResetRequestDoesNotDeleteTokenOrSendAnotherEmail() {

        when(userRepository.findByEmail("student@test.local"))
                .thenReturn(Optional.of(user));

        resetService.requestReset("student@test.local", "192.0.2.10");

        assertThrows(
                RateLimitExceededException.class,
                () -> resetService.requestReset(" Student@Test.Local ", "192.0.2.10")
        );

        verify(tokenRepository, times(1))
                .deleteByUser(user);

        verify(tokenRepository, times(1))
                .save(any(PasswordResetToken.class));

        verify(emailService, times(1))
                .send(anyString(), anyString(), anyString());
    }

    @Test
    void ipLimitBlocksTwentyFirstRequestAcrossDifferentEmails() {
        String sharedIp = "192.0.2.10";

        // Each email is different, so email limits cannot be the reason for the block.
        for (int i = 0; i < 20; i++) {
            String email = "unknown" + i + "@test.local";
            assertDoesNotThrow(() -> resetService.requestReset(email, sharedIp));
        }

        RateLimitExceededException ex = assertThrows(
                RateLimitExceededException.class,
                () -> resetService.requestReset("blocked@test.local", sharedIp)
        );
        assertTrue(ex.getRemainingSeconds() > 0);
        verify(userRepository, never()).findByEmail("blocked@test.local");
        verify(tokenRepository, never()).deleteByUser(any());
        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).send(anyString(), anyString(), anyString());

        // Another IP has an independent quota.
        assertDoesNotThrow(() ->
                resetService.requestReset("blocked@test.local", "198.51.100.8")
        );
    }

    @Test
    void differentIpDoesNotBlockAccountReset() {
        when(userRepository.findByEmail("student@test.local"))
                .thenReturn(Optional.of(user));

        resetService.requestReset("student@test.local", "192.0.2.10");
        assertDoesNotThrow(() -> resetService.requestReset(
                "student@test.local", "198.51.100.8"));

        verify(emailService, times(2))
                .send(anyString(), anyString(), anyString());
    }

    @Test
    void attackerIpsCannotExhaustVictimsOtherIpQuota() {
        when(userRepository.findByEmail("student@test.local"))
                .thenReturn(Optional.of(user));
        for (int i = 1; i <= 5; i++) {
            resetService.requestReset("student@test.local", "203.0.113." + i);
        }
        assertDoesNotThrow(() -> resetService.requestReset(
                "student@test.local", "198.51.100.42"));
    }

    @Test
    void rejectedLimitPreventsCaptchaCall() {
        resetService.requestReset("student@test.local", "192.0.2.10");
        assertThrows(RateLimitExceededException.class,
                () -> resetService.requestResetWithCaptcha(
                        "student@test.local", "192.0.2.10",
                        () -> { throw new AssertionError("Cloudflare must not be called"); }));
    }

    @Test
    void acceptedLimitChecksCaptchaBeforeAccessingUser() {
        boolean captchaRejected = resetService.requestResetWithCaptcha(
                "student@test.local", "192.0.2.10", () -> true);
        assertTrue(captchaRejected);
        verifyNoInteractions(userRepository);
    }

    private PasswordResetToken token(String value, LocalDateTime expiresAt) {
        return PasswordResetToken.builder()
                .id(7L)
                .token(value)
                .user(user)
                .expiresAt(expiresAt)
                .build();
    }
}
package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.TelegramBotService;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelegramLinkServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private TelegramBotService bot;
    @Mock
    private MessageSource messageSource;
    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-03T06:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private TelegramLinkServiceImpl linkService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        user.setFirstName("Айгерим");
        user.setLanguage("ky");
    }

    @Test
    void createLinkStoresOneTimeCodeForFifteenMinutes() {
        when(bot.botUsername()).thenReturn(Optional.of("brain_bot"));

        String url = linkService.createLink(user).orElseThrow();

        String prefix = "https://t.me/brain_bot?start=";
        assertTrue(url.startsWith(prefix));
        String code = url.substring(prefix.length());
        assertTrue(code.matches("[A-Za-z0-9_-]{32}"));
        assertEquals(code, user.getTelegramLinkCode());
        assertEquals(LocalDateTime.now(clock).plusMinutes(15), user.getTelegramLinkExpiresAt());
        verify(userRepository).save(user);
    }

    @Test
    void createLinkWithoutBotGivesNothing() {
        when(bot.botUsername()).thenReturn(Optional.empty());

        assertTrue(linkService.createLink(user).isEmpty());

        assertNull(user.getTelegramLinkCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void startWithValidCodeLinksChatAndAnswersInUserLanguage() {
        user.setTelegramLinkCode("code-1");
        user.setTelegramLinkExpiresAt(LocalDateTime.now(clock).plusMinutes(10));
        when(userRepository.findByTelegramLinkCode("code-1")).thenReturn(Optional.of(user));
        when(userRepository.findByTelegramChatId(42L)).thenReturn(Optional.empty());
        when(messageSource.getMessage(eq("telegram.bot.linked"), any(), eq(Locale.forLanguageTag("ky"))))
                .thenReturn("Туташтырылды");

        linkService.handleUpdate(message("private", "/start code-1", "ru"));

        assertEquals(42L, user.getTelegramChatId());
        assertNull(user.getTelegramLinkCode());
        assertNull(user.getTelegramLinkExpiresAt());
        verify(userRepository).save(user);
        verify(bot).sendMessage(42L, "Туташтырылды");
    }

    @Test
    void expiredCodeDoesNotLink() {
        user.setTelegramLinkCode("code-1");
        user.setTelegramLinkExpiresAt(LocalDateTime.now(clock).minusMinutes(1));
        when(userRepository.findByTelegramLinkCode("code-1")).thenReturn(Optional.of(user));
        when(messageSource.getMessage(eq("telegram.bot.howToLink"), isNull(), eq(Locale.forLanguageTag("en"))))
                .thenReturn("How to connect");

        linkService.handleUpdate(message("private", "/start code-1", "en"));

        assertNull(user.getTelegramChatId());
        verify(userRepository, never()).save(any());
        verify(bot).sendMessage(42L, "How to connect");
    }

    @Test
    void startWithoutCodeExplainsHowToLink() {
        when(messageSource.getMessage(eq("telegram.bot.howToLink"), isNull(), eq(Locale.forLanguageTag("ru"))))
                .thenReturn("Откройте профиль");

        linkService.handleUpdate(message("private", "/start", null));

        verify(userRepository, never()).findByTelegramLinkCode(any());
        verify(bot).sendMessage(42L, "Откройте профиль");
    }

    @Test
    void onlyStartInPrivateChatIsHandled() {
        linkService.handleUpdate(message("group", "/start code-1", "ru"));
        linkService.handleUpdate(message("private", "Привет", "ru"));
        linkService.handleUpdate(new TelegramUpdate(3L, null));
        linkService.handleUpdate(null);

        verifyNoInteractions(userRepository, bot);
    }

    @Test
    void chatOfAnotherAccountMovesToNewOne() {
        User other = new User();
        other.setId(2L);
        other.setTelegramChatId(42L);
        user.setTelegramLinkCode("code-1");
        user.setTelegramLinkExpiresAt(LocalDateTime.now(clock).plusMinutes(10));
        when(userRepository.findByTelegramLinkCode("code-1")).thenReturn(Optional.of(user));
        when(userRepository.findByTelegramChatId(42L)).thenReturn(Optional.of(other));

        linkService.handleUpdate(message("private", "/start code-1", null));

        assertNull(other.getTelegramChatId());
        verify(userRepository).saveAndFlush(other);
        assertEquals(42L, user.getTelegramChatId());
    }

    @Test
    void unlinkForgetsChatAndCode() {
        user.setTelegramChatId(42L);
        user.setTelegramLinkCode("code-1");
        user.setTelegramLinkExpiresAt(LocalDateTime.now(clock));

        linkService.unlink(user);

        assertNull(user.getTelegramChatId());
        assertNull(user.getTelegramLinkCode());
        assertNull(user.getTelegramLinkExpiresAt());
        verify(userRepository).save(user);
    }

    private TelegramUpdate message(String chatType, String text, String languageCode) {
        return new TelegramUpdate(1L, new TelegramUpdate.Message(
                new TelegramUpdate.Chat(42L, chatType), new TelegramUpdate.Sender(languageCode), text));
    }
}

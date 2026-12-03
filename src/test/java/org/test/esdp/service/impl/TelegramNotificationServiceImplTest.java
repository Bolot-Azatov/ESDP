package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.impl.TelegramNotificationServiceImpl.Notification;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelegramNotificationServiceImplTest {

    @Mock
    private ApplicationEventPublisher events;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TelegramBotService bot;
    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private TelegramNotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(notificationService, "baseUrl", "https://brain.test");
    }

    @Test
    void notifyUserPublishesEventWhenBotIsOn() {
        when(bot.isEnabled()).thenReturn(true);

        notificationService.notifyUser(user(5L, 42L, "ru"), "telegram.notify.question.new", "/curator/questions/100");

        verify(events).publishEvent(new Notification(5L, "telegram.notify.question.new", "/curator/questions/100"));
    }

    @Test
    void notifyAdminsPublishesEventWithoutRecipient() {
        when(bot.isEnabled()).thenReturn(true);

        notificationService.notifyAdmins("telegram.notify.feedback.new", "/admin/feedback");

        verify(events).publishEvent(new Notification(null, "telegram.notify.feedback.new", "/admin/feedback"));
    }

    @Test
    void nothingIsPublishedWhenBotIsOff() {
        when(bot.isEnabled()).thenReturn(false);

        notificationService.notifyUser(user(5L, 42L, "ru"), "telegram.notify.question.new", "/curator/questions/100");
        notificationService.notifyAdmins("telegram.notify.feedback.new", "/admin/feedback");

        verifyNoInteractions(events);
    }

    @Test
    void deliverSendsLinkInRecipientLanguage() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, 42L, "en")));
        when(messageSource.getMessage("telegram.notify.question.curatorReply",
                new Object[]{"https://brain.test/cabinet/messages/100"}, Locale.forLanguageTag("en")))
                .thenReturn("You have a new message");

        notificationService.deliver(new Notification(5L, "telegram.notify.question.curatorReply", "/cabinet/messages/100"));

        verify(bot).sendMessage(42L, "You have a new message");
    }

    @Test
    void deliverSkipsUserWithoutTelegramOrBlockedUser() {
        User blocked = user(6L, 43L, "ru");
        blocked.setIsActive(false);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user(5L, null, "ru")));
        when(userRepository.findById(6L)).thenReturn(Optional.of(blocked));

        notificationService.deliver(new Notification(5L, "telegram.notify.question.new", "/curator/questions/1"));
        notificationService.deliver(new Notification(6L, "telegram.notify.question.new", "/curator/questions/1"));

        verify(bot, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void deliverToAdminsSendsToEveryLinkedAdmin() {
        when(userRepository.findByRoleAndTelegramChatIdIsNotNull(User.Role.ADMIN))
                .thenReturn(List.of(user(1L, 11L, "ru"), user(2L, 12L, "ky")));
        when(messageSource.getMessage(eq("telegram.notify.corporate.new"), any(), any(Locale.class)))
                .thenReturn("Новая заявка");

        notificationService.deliver(new Notification(null, "telegram.notify.corporate.new", "/admin/corporate-requests"));

        verify(bot).sendMessage(11L, "Новая заявка");
        verify(bot).sendMessage(12L, "Новая заявка");
    }

    private User user(Long id, Long chatId, String language) {
        User user = new User();
        user.setId(id);
        user.setTelegramChatId(chatId);
        user.setLanguage(language);
        user.setIsActive(true);
        return user;
    }
}

package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.NotificationService;
import org.test.esdp.service.TelegramBotService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TelegramNotificationServiceImpl implements NotificationService {

    private final ApplicationEventPublisher events;
    private final UserRepository userRepository;
    private final TelegramBotService bot;
    private final MessageSource messageSource;

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public void notifyUser(User recipient, String messageKey, String path) {
        if (recipient != null && bot.isEnabled()) {
            events.publishEvent(new Notification(recipient.getId(), messageKey, path));
        }
    }

    @Override
    public void notifyAdmins(String messageKey, String path) {
        if (bot.isEnabled()) {
            events.publishEvent(new Notification(null, messageKey, path));
        }
    }

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void deliver(Notification notification) {
        List<User> recipients = notification.recipientId() == null
                ? userRepository.findByRoleAndTelegramChatIdIsNotNull(User.Role.ADMIN)
                : userRepository.findById(notification.recipientId()).stream().toList();

        for (User user : recipients) {
            if (user.getTelegramChatId() == null || !Boolean.TRUE.equals(user.getIsActive())) {
                continue;
            }
            String text = messageSource.getMessage(notification.messageKey(),
                    new Object[]{baseUrl + notification.path()}, ContentLanguage.localeOf(user.getLanguage()));
            bot.sendMessage(user.getTelegramChatId(), text);
        }
    }

    public record Notification(Long recipientId, String messageKey, String path) {
    }
}

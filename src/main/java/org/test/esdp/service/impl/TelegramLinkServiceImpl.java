package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramLinkServiceImpl implements TelegramLinkService {

    private static final String START_COMMAND = "/start";
    private static final long CODE_LIFETIME_MINUTES = 15;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final TelegramBotService bot;
    private final MessageSource messageSource;
    private final Clock clock;

    @Override
    @Transactional
    public Optional<String> createLink(User user) {
        Optional<String> botName = bot.botUsername();
        if (botName.isEmpty()) {
            return Optional.empty();
        }

        String code = newCode();
        user.setTelegramLinkCode(code);
        user.setTelegramLinkExpiresAt(LocalDateTime.now(clock).plusMinutes(CODE_LIFETIME_MINUTES));
        userRepository.save(user);

        return Optional.of("https://t.me/" + botName.get() + "?start=" + code);
    }

    @Override
    @Transactional
    public void handleUpdate(TelegramUpdate update) {
        TelegramUpdate.Message message = update != null ? update.message() : null;
        if (message == null || message.chat() == null || message.chat().id() == null
                || !"private".equals(message.chat().type())
                || message.text() == null || !message.text().startsWith(START_COMMAND)) {
            return;
        }

        String code = message.text().substring(START_COMMAND.length()).trim();
        String languageCode = message.from() != null ? message.from().languageCode() : null;
        handleStart(message.chat().id(), code, languageCode);
    }

    private void handleStart(long chatId, String code, String languageCode) {
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<User> found = code.isEmpty()
                ? Optional.empty()
                : userRepository.findByTelegramLinkCode(code)
                        .filter(user -> user.getTelegramLinkExpiresAt() != null
                                && user.getTelegramLinkExpiresAt().isAfter(now));

        if (found.isEmpty()) {
            bot.sendMessage(chatId, messageSource.getMessage("telegram.bot.howToLink", null,
                    ContentLanguage.localeOf(languageCode)));
            return;
        }

        User user = found.get();
        userRepository.findByTelegramChatId(chatId)
                .filter(other -> !Objects.equals(other.getId(), user.getId()))
                .ifPresent(other -> {
                    other.setTelegramChatId(null);
                    userRepository.saveAndFlush(other);
                });

        user.setTelegramChatId(chatId);
        user.setTelegramLinkCode(null);
        user.setTelegramLinkExpiresAt(null);
        userRepository.save(user);
        log.info("Пользователь {} подключил Telegram", user.getEmail());

        bot.sendMessage(chatId, messageSource.getMessage("telegram.bot.linked", new Object[]{user.getFirstName()},
                ContentLanguage.localeOf(user.getLanguage())));
    }

    @Override
    @Transactional
    public void unlink(User user) {
        user.setTelegramChatId(null);
        user.setTelegramLinkCode(null);
        user.setTelegramLinkExpiresAt(null);
        userRepository.save(user);
        log.info("Пользователь {} отключил Telegram", user.getEmail());
    }

    private String newCode() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

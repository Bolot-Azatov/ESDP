package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.model.ContentLanguage;
import org.test.esdp.model.User;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;
import org.test.esdp.util.LogMasks;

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
    private final TransactionOperations transactionOperations;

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
    public void handleUpdate(TelegramUpdate update) {
        TelegramUpdate.Message message = update != null ? update.message() : null;
        if (message == null || message.chat() == null || message.chat().id() == null
                || !"private".equals(message.chat().type())
                || message.text() == null || !message.text().startsWith(START_COMMAND)) {
            return;
        }

        final long chatId = message.chat().id();
        final String code = message.text().substring(START_COMMAND.length()).trim();
        final String languageCode = message.from() != null ? message.from().languageCode() : null;

        String reply = transactionOperations.execute(new TransactionCallback<String>() {
            @Override
            public String doInTransaction(TransactionStatus status) {
                return handleStart(chatId, code, languageCode);
            }
        });

        if (reply != null) {
            bot.sendMessage(chatId, reply);
        }
    }

    private String handleStart(long chatId, String code, String languageCode) {
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<User> found = Optional.empty();
        if (!code.isEmpty()) {
            Optional<User> byCode = userRepository.findByTelegramLinkCode(code);
            if (byCode.isPresent() && byCode.get().getTelegramLinkExpiresAt() != null
                    && byCode.get().getTelegramLinkExpiresAt().isAfter(now)) {
                found = byCode;
            }
        }

        if (found.isEmpty()) {
            return messageSource.getMessage("telegram.bot.howToLink", null,
                    ContentLanguage.localeOf(languageCode));
        }

        User user = found.get();
        Optional<User> owner = userRepository.findByTelegramChatId(chatId);
        if (owner.isPresent() && !Objects.equals(owner.get().getId(), user.getId())) {
            log.warn("Попытка привязать Telegram, уже подключённый к пользователю id={}, к пользователю id={}",
                    owner.get().getId(), user.getId());
            return messageSource.getMessage("telegram.bot.alreadyLinked", null,
                    ContentLanguage.localeOf(owner.get().getLanguage()));
        }

        user.setTelegramChatId(chatId);
        user.setTelegramLinkCode(null);
        user.setTelegramLinkExpiresAt(null);
        userRepository.save(user);
        log.info("Пользователь id={} подключил Telegram", user.getId());

        return messageSource.getMessage("telegram.bot.linked",
                new Object[]{user.getFirstName(), LogMasks.maskEmail(user.getEmail())},
                ContentLanguage.localeOf(user.getLanguage()));
    }

    @Override
    @Transactional
    public void unlink(User user) {
        user.setTelegramChatId(null);
        user.setTelegramLinkCode(null);
        user.setTelegramLinkExpiresAt(null);
        userRepository.save(user);
        log.info("Пользователь id={} отключил Telegram", user.getId());
    }

    private String newCode() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

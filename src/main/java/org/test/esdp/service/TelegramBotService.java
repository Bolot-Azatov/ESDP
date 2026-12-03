package org.test.esdp.service;

import org.test.esdp.dto.TelegramUpdate;

import java.util.List;
import java.util.Optional;

public interface TelegramBotService {

    String WEBHOOK_PATH = "/telegram/webhook";

    boolean isEnabled();

    Optional<String> botUsername();

    void sendMessage(long chatId, String text);

    boolean acceptsWebhookSecret(String secret);

    void registerWebhook();

    List<TelegramUpdate> pollUpdates(long offset);
}

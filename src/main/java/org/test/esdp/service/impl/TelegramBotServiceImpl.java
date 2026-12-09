package org.test.esdp.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.TelegramBotService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class TelegramBotServiceImpl implements TelegramBotService {

    private static final String API_URL = "https://api.telegram.org/bot";
    private static final int POLL_TIMEOUT_SECONDS = 5;

    private final RestClient restClient;
    private final UserRepository userRepository;
    private final String token;
    private final String baseUrl;
    private volatile String username;
    private volatile boolean pollingStopped;

    @Autowired
    public TelegramBotServiceImpl(
            UserRepository userRepository,
            @Value("${app.telegram.bot-token:}") String token,
            @Value("${app.base-url}") String baseUrl
    ) {
        this(RestClient.builder().requestFactory(requestFactory()), userRepository, token, baseUrl);
    }

    TelegramBotServiceImpl(RestClient.Builder builder, UserRepository userRepository, String token, String baseUrl) {
        this.token = token == null ? "" : token.trim();
        this.baseUrl = baseUrl;
        this.userRepository = userRepository;
        this.restClient = builder.baseUrl(API_URL + this.token).build();
    }

    @Override
    public boolean isEnabled() {
        return !token.isEmpty();
    }

    @Override
    public Optional<String> botUsername() {
        if (!isEnabled()) {
            return Optional.empty();
        }
        if (username == null) {
            try {
                Map<?, ?> response = restClient.post().uri("/getMe").retrieve().body(Map.class);
                if (response != null && response.get("result") instanceof Map<?, ?> bot
                        && bot.get("username") instanceof String name) {
                    username = name;
                }
            } catch (RestClientException e) {
                logFailure("getMe", e);
            }
        }
        return Optional.ofNullable(username);
    }

    @Override
    public void sendMessage(long chatId, String text) {
        if (!isEnabled() || text == null || text.isBlank()) {
            return;
        }
        try {
            restClient.post()
                    .uri("/sendMessage")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "chat_id", chatId,
                            "text", text,
                            "link_preview_options", Map.of("is_disabled", true)
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 403) {
                userRepository.clearTelegramChatId(chatId);
                log.info("Пользователь заблокировал Telegram-бота, привязка снята");
                return;
            }
            logFailure("sendMessage", e);
        } catch (RestClientException e) {
            logFailure("sendMessage", e);
        }
    }

    @Override
    public boolean acceptsWebhookSecret(String secret) {
        if (!isEnabled() || secret == null) {
            return false;
        }
        return MessageDigest.isEqual(
                webhookSecret().getBytes(StandardCharsets.UTF_8),
                secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    @EventListener(ApplicationReadyEvent.class)
    public void registerWebhook() {
        if (!isEnabled()) {
            log.info("Telegram-бот выключен: TELEGRAM_BOT_TOKEN не задан");
            return;
        }
        if (!usesWebhook()) {
            log.info("Telegram-бот в локальном режиме: адрес сайта {} не https, сообщения забираются через getUpdates",
                    baseUrl);
            return;
        }
        String url = baseUrl + WEBHOOK_PATH;
        try {
            restClient.post()
                    .uri("/setWebhook")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "url", url,
                            "secret_token", webhookSecret(),
                            "allowed_updates", List.of("message")
                    ))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Вебхук Telegram зарегистрирован: {}", url);
        } catch (RestClientException e) {
            logFailure("setWebhook", e);
        }
    }

    @Override
    public List<TelegramUpdate> pollUpdates(long offset) {
        if (!isEnabled() || usesWebhook() || pollingStopped) {
            return List.of();
        }
        try {
            Updates updates = restClient.post()
                    .uri("/getUpdates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "offset", offset,
                            "timeout", POLL_TIMEOUT_SECONDS,
                            "allowed_updates", List.of("message")
                    ))
                    .retrieve()
                    .body(Updates.class);
            return updates != null && updates.result() != null ? updates.result() : List.of();
        } catch (RestClientResponseException e) {
            HttpStatusCode status = e.getStatusCode();
            if (status.is4xxClientError() && status.value() != 429) {
                pollingStopped = true;
                log.warn("Локальный режим Telegram остановлен: HTTP {}",
                        status.value());
                return List.of();
            }
            logFailure("getUpdates", e);
        } catch (RestClientException e) {
            logFailure("getUpdates", e);
        }
        return List.of();
    }

    private boolean usesWebhook() {
        return baseUrl != null && baseUrl.startsWith("https://");
    }

    private String webhookSecret() {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(("webhook:" + token).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private void logFailure(String method, RestClientException e) {

        if (e instanceof RestClientResponseException response) {

            log.warn("Telegram отклонил запрос {}: HTTP {}",
                    method,
                    response.getStatusCode().value());

        } else {

            log.warn("Telegram недоступен ({}): {}",
                    method,
                    e.getClass().getSimpleName());
        }
    }

    private static SimpleClientHttpRequestFactory requestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        return factory;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Updates(List<TelegramUpdate> result) {
    }
}

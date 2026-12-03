package org.test.esdp.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.repository.UserRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TelegramBotServiceImplTest {

    private static final String TOKEN = "123456:test-token";
    private static final String API = "https://api.telegram.org/bot" + TOKEN;

    private final UserRepository userRepository = mock(UserRepository.class);
    private MockRestServiceServer server;
    private TelegramBotServiceImpl bot;

    @BeforeEach
    void setUp() {
        bot = create(TOKEN, "https://brain.test");
    }

    @Test
    void withoutTokenBotIsDisabledAndCallsNothing() {
        bot = create("  ", "http://localhost:8080");

        bot.sendMessage(42L, "Привет");
        bot.registerWebhook();

        assertFalse(bot.isEnabled());
        assertTrue(bot.pollUpdates(0).isEmpty());
        assertTrue(bot.botUsername().isEmpty());
        assertFalse(bot.acceptsWebhookSecret("anything"));
        server.verify();
    }

    @Test
    void sendMessagePostsChatAndText() {
        server.expect(requestTo(API + "/sendMessage"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.chat_id").value(42))
                .andExpect(jsonPath("$.text").value("Новое сообщение"))
                .andRespond(withSuccess("{\"ok\":true}", MediaType.APPLICATION_JSON));

        bot.sendMessage(42L, "Новое сообщение");

        server.verify();
        verify(userRepository, never()).clearTelegramChatId(any());
    }

    @Test
    void blockedBotForgetsChat() {
        server.expect(requestTo(API + "/sendMessage"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"ok\":false,\"error_code\":403,\"description\":\"Forbidden: bot was blocked by the user\"}"));

        bot.sendMessage(42L, "Новое сообщение");

        verify(userRepository).clearTelegramChatId(42L);
    }

    @Test
    void telegramErrorsDoNotBreakCaller() {
        server.expect(ExpectedCount.once(), requestTo(API + "/sendMessage")).andRespond(withServerError());
        server.expect(ExpectedCount.once(), requestTo(API + "/sendMessage"))
                .andRespond(withException(new IOException("timeout")));

        assertDoesNotThrow(() -> bot.sendMessage(42L, "Первое"));
        assertDoesNotThrow(() -> bot.sendMessage(42L, "Второе"));

        server.verify();
        verify(userRepository, never()).clearTelegramChatId(any());
    }

    @Test
    void usernameIsLoadedOnceFromGetMe() {
        server.expect(ExpectedCount.once(), requestTo(API + "/getMe"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":{\"id\":1,\"is_bot\":true,\"username\":\"brain_test_bot\"}}",
                        MediaType.APPLICATION_JSON));

        assertEquals(Optional.of("brain_test_bot"), bot.botUsername());
        assertEquals(Optional.of("brain_test_bot"), bot.botUsername());
        server.verify();
    }

    @Test
    void usernameIsEmptyWhenTelegramIsDown() {
        server.expect(requestTo(API + "/getMe")).andRespond(withException(new IOException("no route")));

        assertTrue(bot.botUsername().isEmpty());
    }

    @Test
    void webhookIsRegisteredWithSecretThatControllerAccepts() {
        AtomicReference<String> body = new AtomicReference<>();
        server.expect(requestTo(API + "/setWebhook"))
                .andExpect(jsonPath("$.url").value("https://brain.test/telegram/webhook"))
                .andExpect(jsonPath("$.allowed_updates[0]").value("message"))
                .andExpect(request -> body.set(((MockClientHttpRequest) request).getBodyAsString()))
                .andRespond(withSuccess("{\"ok\":true,\"result\":true}", MediaType.APPLICATION_JSON));

        bot.registerWebhook();

        server.verify();
        Matcher secret = Pattern.compile("\"secret_token\":\"([0-9a-f]{64})\"").matcher(body.get());
        assertTrue(secret.find());
        assertTrue(bot.acceptsWebhookSecret(secret.group(1)));
        assertFalse(bot.acceptsWebhookSecret("wrong"));
        assertFalse(bot.acceptsWebhookSecret(null));
    }

    @Test
    void webhookIsNotRegisteredForLocalHttpSite() {
        bot = create(TOKEN, "http://localhost:8080");

        bot.registerWebhook();

        server.verify();
    }

    @Test
    void localSiteReadsMessagesByPolling() {
        bot = create(TOKEN, "http://localhost:8080");
        server.expect(requestTo(API + "/getUpdates"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.offset").value(7))
                .andExpect(jsonPath("$.allowed_updates[0]").value("message"))
                .andRespond(withSuccess("""
                        {"ok":true,"result":[{"update_id":7,"message":{"message_id":1,
                         "from":{"id":42,"language_code":"ky"},
                         "chat":{"id":42,"type":"private"},"text":"/start abc"}}]}
                        """, MediaType.APPLICATION_JSON));

        List<TelegramUpdate> updates = bot.pollUpdates(7);

        server.verify();
        assertEquals(1, updates.size());
        TelegramUpdate update = updates.getFirst();
        assertEquals(7L, update.updateId());
        assertEquals(42L, update.message().chat().id());
        assertEquals("/start abc", update.message().text());
        assertEquals("ky", update.message().from().languageCode());
    }

    @Test
    void siteWithWebhookDoesNotPoll() {
        assertTrue(bot.pollUpdates(0).isEmpty());

        server.verify();
    }

    @Test
    void pollingStopsWhenTelegramRefusesIt() {
        bot = create(TOKEN, "http://localhost:8080");
        server.expect(ExpectedCount.once(), requestTo(API + "/getUpdates"))
                .andRespond(withStatus(HttpStatus.CONFLICT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"ok\":false,\"error_code\":409,\"description\":\"Conflict: can't use getUpdates method while webhook is active\"}"));

        assertTrue(bot.pollUpdates(0).isEmpty());
        assertTrue(bot.pollUpdates(0).isEmpty());

        server.verify();
    }

    @Test
    void pollingContinuesAfterTemporaryFailure() {
        bot = create(TOKEN, "http://localhost:8080");
        server.expect(ExpectedCount.once(), requestTo(API + "/getUpdates")).andRespond(withServerError());
        server.expect(ExpectedCount.once(), requestTo(API + "/getUpdates"))
                .andRespond(withException(new IOException("timeout")));
        server.expect(ExpectedCount.once(), requestTo(API + "/getUpdates"))
                .andRespond(withSuccess("{\"ok\":true,\"result\":[]}", MediaType.APPLICATION_JSON));

        assertTrue(bot.pollUpdates(0).isEmpty());
        assertTrue(bot.pollUpdates(0).isEmpty());
        assertTrue(bot.pollUpdates(0).isEmpty());

        server.verify();
    }

    private TelegramBotServiceImpl create(String token, String baseUrl) {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        return new TelegramBotServiceImpl(builder, userRepository, token, baseUrl);
    }
}

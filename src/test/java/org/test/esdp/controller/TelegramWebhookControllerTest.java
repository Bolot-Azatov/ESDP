package org.test.esdp.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TelegramWebhookController.class)
class TelegramWebhookControllerTest extends ControllerTestBase {

    private static final String SECRET_HEADER = "X-Telegram-Bot-Api-Secret-Token";

    @MockitoBean
    private TelegramBotService bot;
    @MockitoBean
    private TelegramLinkService linkService;

    @Test
    void requestWithoutSecretIsForbidden() throws Exception {
        mockMvc.perform(post("/telegram/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(START_UPDATE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(linkService);
    }

    @Test
    void requestWithWrongSecretIsForbidden() throws Exception {
        when(bot.acceptsWebhookSecret("wrong")).thenReturn(false);

        mockMvc.perform(post("/telegram/webhook")
                        .header(SECRET_HEADER, "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(START_UPDATE))
                .andExpect(status().isForbidden());

        verifyNoInteractions(linkService);
    }

    @Test
    void updateWithSecretGoesToLinkServiceWithoutLoginAndCsrf() throws Exception {
        when(bot.acceptsWebhookSecret("s3cret")).thenReturn(true);

        mockMvc.perform(post("/telegram/webhook")
                        .header(SECRET_HEADER, "s3cret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(START_UPDATE))
                .andExpect(status().isOk());

        ArgumentCaptor<TelegramUpdate> captor = ArgumentCaptor.forClass(TelegramUpdate.class);
        verify(linkService).handleUpdate(captor.capture());
        TelegramUpdate.Message message = captor.getValue().message();
        assertEquals(1L, captor.getValue().updateId());
        assertEquals(42L, message.chat().id());
        assertEquals("private", message.chat().type());
        assertEquals("/start abc", message.text());
        assertEquals("ky", message.from().languageCode());
    }

    @Test
    void unknownUpdateTypesAreAccepted() throws Exception {
        when(bot.acceptsWebhookSecret("s3cret")).thenReturn(true);

        mockMvc.perform(post("/telegram/webhook")
                        .header(SECRET_HEADER, "s3cret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"update_id\":2,\"edited_message\":{}}"))
                .andExpect(status().isOk());

        ArgumentCaptor<TelegramUpdate> captor = ArgumentCaptor.forClass(TelegramUpdate.class);
        verify(linkService).handleUpdate(captor.capture());
        assertNull(captor.getValue().message());
    }

    @Test
    void errorWhileHandlingStillAnswersOk() throws Exception {
        when(bot.acceptsWebhookSecret("s3cret")).thenReturn(true);
        doThrow(new IllegalStateException("db down")).when(linkService).handleUpdate(any());

        mockMvc.perform(post("/telegram/webhook")
                        .header(SECRET_HEADER, "s3cret")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(START_UPDATE))
                .andExpect(status().isOk());
    }

    private static final String START_UPDATE = """
            {"update_id":1,"message":{"message_id":5,
             "from":{"id":42,"is_bot":false,"first_name":"Айгерим","language_code":"ky"},
             "chat":{"id":42,"type":"private"},"date":1764720000,"text":"/start abc"}}
            """;
}

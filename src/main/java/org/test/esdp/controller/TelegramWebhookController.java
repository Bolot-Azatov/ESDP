package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

@RestController
@RequiredArgsConstructor
@Slf4j
public class TelegramWebhookController {

    private final TelegramBotService bot;
    private final TelegramLinkService linkService;

    @PostMapping(TelegramBotService.WEBHOOK_PATH)
    public ResponseEntity<Void> webhook(
            @RequestHeader(name = "X-Telegram-Bot-Api-Secret-Token", required = false) String secret,
            @RequestBody(required = false) TelegramUpdate update
    ) {
        if (!bot.acceptsWebhookSecret(secret)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            linkService.handleUpdate(update);
        } catch (RuntimeException e) {
            log.error("Ошибка обработки обновления Telegram", e);
        }
        return ResponseEntity.ok().build();
    }
}

package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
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

        linkService.handleUpdate(update);
        return ResponseEntity.ok().build();
    }
}

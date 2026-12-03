package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class TelegramUpdatePoller {

    private final TelegramBotService bot;
    private final TelegramLinkService linkService;
    private long offset;

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.SECONDS)
    public void poll() {
        for (TelegramUpdate update : bot.pollUpdates(offset)) {
            offset = Math.max(offset, update.updateId() + 1);
            linkService.handleUpdate(update);
        }
    }
}

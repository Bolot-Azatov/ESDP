package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.service.TelegramBotService;
import org.test.esdp.service.TelegramLinkService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TelegramUpdatePollerTest {

    @Mock
    private TelegramBotService bot;
    @Mock
    private TelegramLinkService linkService;

    @InjectMocks
    private TelegramUpdatePoller poller;

    @Test
    void updatesGoToLinkServiceAndAreNotReadAgain() {
        TelegramUpdate first = new TelegramUpdate(5L, null);
        TelegramUpdate second = new TelegramUpdate(6L, null);
        when(bot.pollUpdates(0)).thenReturn(List.of(first, second));

        poller.poll();
        poller.poll();

        InOrder order = inOrder(bot, linkService);
        order.verify(bot).pollUpdates(0);
        order.verify(linkService).handleUpdate(first);
        order.verify(linkService).handleUpdate(second);
        order.verify(bot).pollUpdates(7);
    }

    @Test
    void brokenUpdateIsNotRetriedForever() {
        TelegramUpdate broken = new TelegramUpdate(5L, null);
        when(bot.pollUpdates(0)).thenReturn(List.of(broken));
        doThrow(new IllegalStateException("База недоступна")).when(linkService).handleUpdate(broken);

        assertThrows(IllegalStateException.class, poller::poll);
        poller.poll();

        verify(bot).pollUpdates(6);
    }

    @Test
    void nothingHappensWithoutUpdates() {
        poller.poll();

        verify(bot).pollUpdates(0);
        verifyNoInteractions(linkService);
    }
}

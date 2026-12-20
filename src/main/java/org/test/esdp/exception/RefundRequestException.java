package org.test.esdp.exception;

import lombok.Getter;

/**
 * Заявку на возврат нельзя создать или рассмотреть. messageKey — ключ текста ошибки
 * в messages/*.properties, контроллер показывает его на языке пользователя.
 */
@Getter
public class RefundRequestException extends RuntimeException {

    private final String messageKey;

    public RefundRequestException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }
}

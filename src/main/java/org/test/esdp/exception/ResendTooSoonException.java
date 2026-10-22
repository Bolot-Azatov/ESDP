package org.test.esdp.exception;

import lombok.Getter;

@Getter
public class ResendTooSoonException extends RuntimeException {

    private final long secondsLeft;

    public ResendTooSoonException(long secondsLeft) {
        super("Повторно отправить письмо можно через " + secondsLeft + " сек.");
        this.secondsLeft = secondsLeft;
    }
}

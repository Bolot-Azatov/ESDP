package org.test.esdp.exception;

public class WrongPasswordException extends RuntimeException {

    public WrongPasswordException() {
        super("Неверный текущий пароль");
    }
}

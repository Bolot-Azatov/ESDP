package org.test.esdp.exception;

public class SelfBlockException extends RuntimeException {
    public SelfBlockException(String message) {
        super(message);
    }
}

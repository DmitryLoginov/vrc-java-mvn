package dev.d25.vrc.exception;

public class LoadConfigException extends RuntimeException {
    public LoadConfigException(String message) {
        super(message);
    }

    public LoadConfigException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

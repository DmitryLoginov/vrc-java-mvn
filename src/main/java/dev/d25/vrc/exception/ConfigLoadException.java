package dev.d25.vrc.exception;

public class ConfigLoadException extends RuntimeException {
    public ConfigLoadException(String message) {
        super(message);
    }

    public ConfigLoadException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

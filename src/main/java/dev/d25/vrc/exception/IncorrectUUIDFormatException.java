package dev.d25.vrc.exception;

/**
 * Выбрасывается, если строка с UUID имеет некорректный формат.
 */
public class IncorrectUUIDFormatException extends RuntimeException {
    /**
     * Создаёт объект {@code IncorrectUUIDFormatException} с описанием ошибки
     * @param message описание ошибки
     */
    public IncorrectUUIDFormatException(String message) {
        super(message);
    }
}

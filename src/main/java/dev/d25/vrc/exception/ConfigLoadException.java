package dev.d25.vrc.exception;

/**
 * Выбрасывается, если по какой-то причине не удалось загрузить файл с конфигурацией.
 */
public class ConfigLoadException extends RuntimeException {
    /**
     * Создаёт объект {@code ConfigLoadException} с описанием ошибки
     * @param message описание ошибки
     */
    public ConfigLoadException(String message) {
        super(message);
    }

    /**
     * Создаёт объект {@code ConfigLoadException} с описанием ошибки и причиной, которая её вызвала
     * @param message описание ошибки
     * @param throwable исключение, которое возникло при загрузке файла конфигурации
     */
    public ConfigLoadException(String message, Throwable throwable) {
        super(message, throwable);
    }
}

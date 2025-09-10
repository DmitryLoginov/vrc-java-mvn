package dev.d25.vrc.exception;

/**
 * Выбрасывается при попытке инициализации конфигурации, когда файл конфигурации уже загружен.
 */
public class ConfigNotInitializedException extends RuntimeException {
    /**
     * Создаёт объект {@code ConfigNotInitializedException} с описанием ошибки
     * @param message описание ошибки
     */
    public ConfigNotInitializedException(String message) {
        super(message);
    }
}

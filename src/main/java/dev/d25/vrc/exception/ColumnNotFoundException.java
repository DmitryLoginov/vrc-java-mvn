package dev.d25.vrc.exception;

/**
 * Выбрасывается, если искомый столбец не найден в файле.
 */
public class ColumnNotFoundException extends RuntimeException {
    /**
     * Создаёт объект {@code ColumnNotFoundException} с описанием ошибки
     * @param message описание ошибки
     */
    public ColumnNotFoundException(String message) {
        super(message);
    }
}

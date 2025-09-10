package dev.d25.vrc.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Утилитарный класс для работы со строками.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StringUtils {
    /**
     * Опреляет, является ли поданная на вход строка {@code null} или пустой
     * @param string любая строка
     * @return {@code true}, если строка не {@code null} и не пустая, в противном случае - {@code false}
     */
    public static boolean isNullOrEmpty(String string) {
        if (string == null) {
            return true;
        }

        return string.isBlank();
    }
}

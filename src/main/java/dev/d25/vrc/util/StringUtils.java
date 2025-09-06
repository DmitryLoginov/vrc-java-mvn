package dev.d25.vrc.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StringUtils {
    public static boolean isNullOrEmpty(String string) {
        if (string == null) {
            return true;
        }

        return string.isBlank();
    }
}

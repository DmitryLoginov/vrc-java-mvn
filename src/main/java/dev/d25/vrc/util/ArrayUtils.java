package dev.d25.vrc.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.function.Predicate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayUtils {
    public static <T> int indexOf(T[] array, T value) throws IllegalArgumentException {
        if (array == null) {
            throw new IllegalArgumentException("Array was null");
        }

        if (value == null) {
            throw new IllegalArgumentException("Value was null");
        }

        for (int i = 0; i < array.length; i++) {
            if (Objects.equals(array[i], value)) {
                return i;
            }
        }

        return -1;
    }

    public static <T> int indexOf(T[] array, Predicate<T> predicate) throws IllegalArgumentException {
        if (array == null) {
            throw new IllegalArgumentException("Array was null");
        }

        for (int i = 0; i < array.length; i++) {
            if (predicate.test(array[i])) {
                return i;
            }
        }

        return -1;
    }

    public static <T> boolean contains(T[] array, T value) throws IllegalArgumentException {
        if (array == null) {
            throw new IllegalArgumentException("Array was null");
        }

        if (value == null) {
            throw new IllegalArgumentException("Value was null");
        }

        for (T t : array) {
            if (Objects.equals(t, value)) {
                return true;
            }
        }

        return false;
    }
}

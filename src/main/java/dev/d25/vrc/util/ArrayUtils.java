package dev.d25.vrc.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Утилитарный класс для работы с массивами.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayUtils {
    /**
     * Определяет индекс первого вхождения элемента {@code value} в массиве {@code array}
     * @param array массив для поиска
     * @param value искомое значение
     * @return индекс первого вхождения
     * @param <T> тип массива и значения
     * @throws IllegalArgumentException если массив или искомое значение были {@code null}
     */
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

    /**
     * Определяет индекс первого вхождения элемента массива {@code array},
     * который удовлетворяет условию {@code predicate}
     * @param array массив для поиска
     * @param predicate предикат, определяющий условие поиска
     * @return индекс первого вхождения
     * @param <T> тип массива и предиката
     * @throws IllegalArgumentException если массив был {@code null}
     */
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

    /**
     * Определяет, содержит ли массив {@code array} элемент {@code value}
     * @param array массив для поиска
     * @param value искомое значение
     * @return {@code true}, если массив содержит элемент, в противном случае - {@code false}
     * @param <T> тип массива и значения
     * @throws IllegalArgumentException если массив или искомое значение были {@code null}
     */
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

package dev.d25.vrc.model;

import java.util.Objects;

/**
 * Класс для хранения ключа, состоящего из пары значений.
 * @param value1 Первое значение
 * @param value2 Второе значение
 * @param <T1> Тип первого значения
 * @param <T2> Тип второго значения
 */
public record CompositeKey<T1, T2>(T1 value1, T2 value2) {

    @Override
    public String toString() {
        return "[" + value1.toString() + "; " + value2.toString() + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (this.getClass() != obj.getClass()) return false;

        CompositeKey<?, ?> other = (CompositeKey<?, ?>) obj;

        return Objects.equals(value1, other.value1())
                && Objects.equals(value2, other.value2());
    }
}

package dev.d25.vrc.model;

import java.util.Objects;

public class Tuple<T1, T2> {
    private final T1 value1;
    private final T2 value2;

    public Tuple(T1 value1, T2 value2) {
        this.value1 = value1;
        this.value2 = value2;
    }

    public T1 getValue1() {
        return value1;
    }

    public T2 getValue2() {
        return value2;
    }

    @Override
    public String toString() {
        return "[" + value1.toString() + "; " + value2.toString() + "]";
    }

    @Override
    public int hashCode() {
        return Objects.hash(value1, value2);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (this.getClass() != obj.getClass()) return false;
        Tuple<?, ?> other = (Tuple<?, ?>) obj;

        return Objects.equals(value1, other.getValue1())
                && Objects.equals(value2, other.getValue2());
    }
}

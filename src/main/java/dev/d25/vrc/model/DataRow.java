package dev.d25.vrc.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

/**
 * Класс для хранения строки с данными.
 */
@Getter
@AllArgsConstructor
public class DataRow {
    private String[] originalData;
    private long originalRowIndex;
    private final CompositeKey<UUID, String> key;
    @Setter
    private String lookupValue;

    @Override
    public String toString() {
        return key.toString() + " : " + lookupValue;
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (this.getClass() != obj.getClass()) return false;

        DataRow other = (DataRow) obj;

        return Objects.equals(other.key, this.key);
    }
}

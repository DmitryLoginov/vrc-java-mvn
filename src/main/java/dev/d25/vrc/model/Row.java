package dev.d25.vrc.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Row {
    private final Tuple<UUID, String> key;
    @Setter
    private String value;

    @Override
    public String toString() {
        return key.toString() + " : " + value;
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

        Row other = (Row) obj;

        return Objects.equals(other.key, this.key);
    }
}

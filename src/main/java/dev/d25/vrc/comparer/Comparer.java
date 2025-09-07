package dev.d25.vrc.comparer;

import dev.d25.vrc.model.File;
import dev.d25.vrc.model.Row;
import dev.d25.vrc.util.StringUtils;

import java.util.Objects;
import java.util.Optional;

public final class Comparer {
    public static void getJustifications(File base, File reference) {
        for (Row row : base.getData()) {
            if (!StringUtils.isNullOrEmpty(row.getValue())) {
                continue;
            }

            Optional<Row> maybeRow = reference.getData().stream()
                    .filter(item -> Objects.equals(item.getKey(), row.getKey()))
                    .findFirst();

            if (maybeRow.isEmpty()) {
                continue;
            }

            String just = maybeRow.get().getValue();

            if (StringUtils.isNullOrEmpty(just)) {
                continue;
            }

            row.setValue(just);
        }
    }
}

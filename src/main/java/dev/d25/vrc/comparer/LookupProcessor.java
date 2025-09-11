package dev.d25.vrc.comparer;

import dev.d25.vrc.model.FileWrapper;
import dev.d25.vrc.model.DataRow;
import dev.d25.vrc.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class LookupProcessor {
    public static void lookup(FileWrapper base, FileWrapper reference) {
        for (DataRow dataRow : base.getData()) {
            if (!StringUtils.isNullOrEmpty(dataRow.getLookupValue())) {
                continue;
            }

            Optional<DataRow> maybeRow = reference.getData().stream()
                    .filter(item -> Objects.equals(item.getKey(), dataRow.getKey()))
                    .findFirst();

            if (maybeRow.isEmpty()) {
                continue;
            }

            String just = maybeRow.get().getLookupValue();

            if (StringUtils.isNullOrEmpty(just)) {
                continue;
            }

            dataRow.setLookupValue(just);
        }
    }

    public static void lookup(FileWrapper base, List<FileWrapper> references) {
        for (FileWrapper reference : references) {
            lookup(base, reference);
        }
    }
}

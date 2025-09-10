package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import dev.d25.vrc.exception.ColumnNotFoundException;
import dev.d25.vrc.util.ArrayUtils;
import dev.d25.vrc.util.StringUtils;
import lombok.Getter;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class CsvWrapper implements FileWrapper {
    @Getter
    private final HeaderRow header;
    @Getter
    private final Set<DataRow> data;

    public CsvWrapper(String filePath, boolean hasLookupColumn) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .get()
                .parse(Files.newBufferedReader(Path.of(filePath)));

        List<CSVRecord> records = parser.getRecords();
        String[] headerRecord = records.getFirst().values();
        int guidColumn = ArrayUtils.indexOf(headerRecord,
                item -> ArrayUtils.contains(ConfigService.getConfig().getObjectUidHeaders(), item));
        int textColumn = ArrayUtils.indexOf(headerRecord,
                item -> ArrayUtils.contains(ConfigService.getConfig().getWarningHeaders(), item));
        int lookupColumn = ArrayUtils.indexOf(headerRecord,
                item -> ArrayUtils.contains(ConfigService.getConfig().getJustificationHeaders(), item));

        if (guidColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с Uid объекта");
        }
        if (textColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с текстом предупреждения");
        }
        if (hasLookupColumn && lookupColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с обоснованием");
        }

        header = new HeaderRow(headerRecord, 0);

        data = new HashSet<>();

        for (CSVRecord record : records.stream().skip(1).toList()) {
            // TODO: check incorrect guid format
            UUID guid = UUID.fromString(record.get(guidColumn));
            String text = record.get(textColumn);
            String value = hasLookupColumn
                    ? record.get(lookupColumn)
                    : null;

            if (hasLookupColumn && StringUtils.isNullOrEmpty(value)) {
                continue;
            }

            DataRow dataRow = new DataRow(record.values(), record.getRecordNumber(),
                    new CompositeKey<>(guid, text), value);

            data.add(dataRow);
        }
    }
}

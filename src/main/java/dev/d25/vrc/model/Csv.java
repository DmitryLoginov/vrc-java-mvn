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

public class Csv implements File {
    @Getter
    private final Set<Row> data;

    public Csv(String filePath, boolean hasJustificationColumn) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .get()
                .parse(Files.newBufferedReader(Path.of(filePath)));

        List<CSVRecord> records = parser.getRecords();
        String[] header = records.getFirst().values();
        int guidColumn = ArrayUtils.indexOf(header,
                item -> ArrayUtils.contains(ConfigService.getConfig().getObjectUidHeaders(), item));
        int textColumn = ArrayUtils.indexOf(header,
                item -> ArrayUtils.contains(ConfigService.getConfig().getWarningHeaders(), item));
        int justificationColumn = ArrayUtils.indexOf(header,
                item -> ArrayUtils.contains(ConfigService.getConfig().getJustificationHeaders(), item));

        if (guidColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с Uid объекта");
        }
        if (textColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с текстом предупреждения");
        }
        if (hasJustificationColumn && justificationColumn == -1) {
            throw new ColumnNotFoundException("Не найден столбец с обоснованием");
        }

        data = new HashSet<>();

        for (CSVRecord record : records.stream().skip(1).toList()) {
            // TODO: check incorrect guid format
            UUID guid = UUID.fromString(record.get(guidColumn));
            String text = record.get(textColumn);
            String value = hasJustificationColumn
                    ? record.get(justificationColumn)
                    : null;

            if (hasJustificationColumn && StringUtils.isNullOrEmpty(value)) {
                continue;
            }

            Row row = new Row(new Tuple<>(guid, text), value);

            data.add(row);
        }
    }
}

package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import dev.d25.vrc.exception.ColumnNotFoundException;
import dev.d25.vrc.exception.IncorrectUUIDFormatException;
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

/**
 * Класс-обёртка для CSV-файлов.
 */
public class CsvWrapper implements FileWrapper {
    @Getter
    private final HeaderRow header;
    @Getter
    private final Set<DataRow> data;

    /**
     * Создаёт объект класса {@code CsvWrapper}
     * @param filePath путь к файлу
     * @param hasLookupColumn {@code true}, если файл содержит искомый столбец
     * @throws IOException при возникновении проблем с загрузкой файла
     */
    public CsvWrapper(String filePath, boolean hasLookupColumn) throws IOException {
        CSVParser parser = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .get()
                .parse(Files.newBufferedReader(Path.of(filePath)));

        // Все строки файла
        List<CSVRecord> records = parser.getRecords();
        // Строка-заголовок
        String[] headerRecord = records.getFirst().values();
        // Поиск ключевых столбцов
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

        // Формирование сета с DataRow
        for (CSVRecord record : records.stream().skip(1).toList()) {
            UUID guid;
            try {
                guid = UUID.fromString(record.get(guidColumn));
            } catch (IllegalArgumentException exception) {
                throw new IncorrectUUIDFormatException(String.format("Строка %d имеет формат, не соответствующий UUID",
                        record.getRecordNumber()));
            }
            String text = record.get(textColumn);
            String value = hasLookupColumn
                    ? record.get(lookupColumn)
                    : null;

            // Если есть искомый столбец, то сохранение исходных данных не требуется
            if (hasLookupColumn) {
                // Не сохраняем строку, если значение в искомом столбце отсутствует
                if (StringUtils.isNullOrEmpty(value)) {
                    continue;
                }

                DataRow dataRow = new DataRow(null, record.getRecordNumber(),
                        new CompositeKey<>(guid, text), value);

                data.add(dataRow);
            } else { // Если искомого столбца нет, то сохраняем исходные данные
                DataRow dataRow = new DataRow(record.values(), record.getRecordNumber(),
                        new CompositeKey<>(guid, text), null);

                data.add(dataRow);
            }
        }
    }
}

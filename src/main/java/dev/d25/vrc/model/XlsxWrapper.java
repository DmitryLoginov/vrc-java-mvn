package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import dev.d25.vrc.exception.ColumnNotFoundException;
import dev.d25.vrc.exception.IncorrectUUIDFormatException;
import dev.d25.vrc.util.ArrayUtils;
import dev.d25.vrc.util.StringUtils;
import lombok.Getter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.*;

/**
 * Класс-обёртка для XLSX-файлов.
 */
public class XlsxWrapper implements FileWrapper {
    @Getter
    private final HeaderRow header;
    @Getter
    private final Set<DataRow> data;
    private final DataFormatter formatter = new DataFormatter(Locale.US);

    /**
     * Создаёт объект класса {@code XlsxWrapper}
     * @param filePath путь к файлу
     * @param hasLookupColumn {@code true}, если файл содержит искомый столбец
     * @throws IOException при возникновении проблем с загрузкой файла
     */
    public XlsxWrapper(String filePath, boolean hasLookupColumn) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(filePath)) {
            Sheet sheet = workbook.getSheetAt(0);
            // Строка-заголовок
            Row headerRow = sheet.getRow(0);

            // Поиск ключевых столбцов
            int guidColumn = -1, textColumn = -1, lookupColumn = -1;
            for (Cell cell : headerRow) {
                if (StringUtils.isNullOrEmpty(cell.getStringCellValue())) {
                    continue;
                }

                if (ArrayUtils.contains(ConfigService.getConfig().getObjectUidHeaders(), cell.getStringCellValue())) {
                    guidColumn = cell.getColumnIndex();
                }
                if (ArrayUtils.contains(ConfigService.getConfig().getWarningHeaders(), cell.getStringCellValue())) {
                    textColumn = cell.getColumnIndex();
                }
                if (ArrayUtils.contains(ConfigService.getConfig().getJustificationHeaders(), cell.getStringCellValue())) {
                    lookupColumn = cell.getColumnIndex();
                }
            }

            if (guidColumn == -1) {
                throw new ColumnNotFoundException("Не найден столбец с Uid объекта");
            }
            if (textColumn == -1) {
                throw new ColumnNotFoundException("Не найден столбец с текстом предупреждения");
            }
            if (hasLookupColumn && lookupColumn == -1) {
                throw new ColumnNotFoundException("Не найден столбец с обоснованием");
            }
            
            List<String> headerCellValues = getCellValuesAsString(headerRow);
            header = new HeaderRow(headerCellValues.toArray(new String[0]), headerRow.getRowNum());

            data = new HashSet<>();

            // Формирование сета с DataRow
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Пропускаем заголовок
                UUID guid;
                try {
                    guid = UUID.fromString(getCellValueAsString(row.getCell(guidColumn)));
                } catch (IllegalArgumentException exception) {
                    throw new IncorrectUUIDFormatException(String.format("Строка %d имеет формат, не соответствующий UUID",
                            row.getRowNum()));
                }
                String text = getCellValueAsString(row.getCell(textColumn));
                String value = hasLookupColumn
                        ? getCellValueAsString(row.getCell(lookupColumn))
                        : null;
                // Если есть искомый столбец, то сохранение исходных данных не требуется
                if (hasLookupColumn) {
                    // Не сохраняем строку, если значение в искомом столбце отсутствует
                    if (StringUtils.isNullOrEmpty(value)) {
                        continue;
                    }

                    DataRow dataRow = new DataRow(null, row.getRowNum(),
                            new CompositeKey<>(guid, text), value);

                    data.add(dataRow);
                } else { // Если искомого столбца нет, то сохраняем исходные данные
                    List<String> dataCellValues = getCellValuesAsString(row);
                    DataRow dataRow = new DataRow(dataCellValues.toArray(new String[0]), row.getRowNum(),
                            new CompositeKey<>(guid, text), null);

                    data.add(dataRow);
                }
            }
        }
    }

    /**
     * Возвращает список со значениями столбцов в строке
     * @param row строка, значения которой необходимо получить
     * @return список строк {@code List<String>}
     */
    private List<String> getCellValuesAsString(Row row) {
        List<String> cellValues = new ArrayList<>();
        for (Cell cell : row) {
            String cellValue = formatter.formatCellValue(cell);
            cellValues.add(cellValue);
        }

        return cellValues;
    }

    /**
     * Возвращает строковое значение ячейки
     * @param cell ячейка
     * @return значение ячейки в формате строки
     */
    private String getCellValueAsString(Cell cell) {
        return formatter.formatCellValue(cell);
    }
}

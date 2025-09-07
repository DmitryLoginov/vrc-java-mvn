package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import dev.d25.vrc.exception.ColumnNotFoundException;
import dev.d25.vrc.util.ArrayUtils;
import dev.d25.vrc.util.StringUtils;
import lombok.Getter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbookFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.nio.file.Path;
import java.util.UUID;

public class Xlsx {
    @Getter
    private final Set<Row> data;

    public Xlsx(String filePath, boolean hasJustificationColumn) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(filePath)) {
            Sheet sheet = workbook.getSheetAt(0);
            var header = sheet.getRow(0);

            int guidColumn = -1, textColumn = -1, justificationColumn = -1;
            for (Cell cell : header) {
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
                    justificationColumn = cell.getColumnIndex();
                }
            }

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

            for (var excelRow : sheet) {
                if (excelRow.getRowNum() == 0) continue; // Пропускаем заголовок
                // TODO: check incorrect guid format
                UUID guid = UUID.fromString(excelRow.getCell(guidColumn).getStringCellValue());
                String text = excelRow.getCell(textColumn).getStringCellValue();
                String value = hasJustificationColumn
                        ? excelRow.getCell(justificationColumn).getStringCellValue()
                        : null;

                if (hasJustificationColumn && StringUtils.isNullOrEmpty(value)) {
                    continue;
                }

                Row row = new Row(new Tuple<>(guid, text), value);

                data.add(row);
            }
        }
    }
}

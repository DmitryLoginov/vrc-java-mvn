package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import dev.d25.vrc.exception.ColumnNotFoundException;
import dev.d25.vrc.util.ArrayUtils;
import dev.d25.vrc.util.StringUtils;
import lombok.Getter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.util.*;

public class XlsxWrapper implements FileWrapper {
    @Getter
    private final HeaderRow header;
    @Getter
    private final Set<DataRow> data;

    public XlsxWrapper(String filePath, boolean hasLookupColumn) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(filePath)) {
            Sheet sheet = workbook.getSheetAt(0);
            org.apache.poi.ss.usermodel.Row headerRow = sheet.getRow(0);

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
            
            List<String> cellValues = new ArrayList<>();
            DataFormatter formatter = new DataFormatter(Locale.US);
            for (Cell cell : headerRow) {
                String cellValue = formatter.formatCellValue(cell);
                cellValues.add(cellValue);
            }
            header = new HeaderRow(cellValues.toArray(new String[0]), headerRow.getRowNum());

            data = new HashSet<>();

            for (org.apache.poi.ss.usermodel.Row excelRow : sheet) {
                if (excelRow.getRowNum() == 0) continue; // Пропускаем заголовок
                // TODO: check incorrect guid format
                String guidCellValue = formatter.formatCellValue(excelRow.getCell(guidColumn));
                UUID guid = UUID.fromString(guidCellValue);
                String text = formatter.formatCellValue(excelRow.getCell(textColumn));
                String value = hasLookupColumn
                        ? formatter.formatCellValue(excelRow.getCell(lookupColumn))
                        : null;

                if (hasLookupColumn && StringUtils.isNullOrEmpty(value)) {
                    continue;
                }

                cellValues = new ArrayList<>();
                for (Cell cell : excelRow) {
                    String cellValue = formatter.formatCellValue(cell);
                    cellValues.add(cellValue);
                }

                DataRow dataRow = new DataRow(cellValues.toArray(new String[0]), excelRow.getRowNum(),
                        new CompositeKey<>(guid, text), value);

                data.add(dataRow);
            }
        }
    }
}

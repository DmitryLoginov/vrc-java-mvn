package dev.d25.vrc.model;

import dev.d25.vrc.config.ConfigService;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class XlsxWrapperTest {
    @BeforeAll
    static void initConfig() {
        ConfigService.initialize();
    }

    @Test
    void shouldLoadXlsxFileWithoutLookupValue() {
        try {
            File testFile = File.createTempFile("test", ".xlsx");
            testFile.deleteOnExit();

            StringBuilder sb = new StringBuilder();

            String header = "Тип;RuleUid;RuleId;ObjectUid;ObjectId;ClassName;ObjName;Text;Groups;MAName;ODUName";

            UUID randomRuleUid1 = UUID.randomUUID();
            UUID randomObjectUid1 = UUID.randomUUID();
            String row1 = String.format("Предупреждение;%s;1;%s;1;cl;n;t;g;m;o", randomRuleUid1, randomObjectUid1);

            UUID randomRuleUid2 = UUID.randomUUID();
            UUID randomObjectUid2 = UUID.randomUUID();
            String row2 = String.format("Ошибка;%s;2;%s;2;cl;n;t;g;m;o", randomRuleUid2, randomObjectUid2);

            sb.append(header).append("\n");
            sb.append(row1).append("\n");
            sb.append(row2).append("\n");

            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("test");

                String[] lines = sb.toString().split("\\n");
                int rowNum = 0;

                for (String line : lines) {
                    // Пропускаем пустые строки
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    // Разбиваем строку на значения
                    String[] values = line.split(";", -1); // -1 сохраняет пустые значения в конце

                    Row row = sheet.createRow(rowNum++);

                    for (int i = 0; i < values.length; i++) {
                        Cell cell = row.createCell(i);
                        String value = values[i].trim();
                        cell.setCellValue(value);
                    }
                }

                try (FileOutputStream outputStream = new FileOutputStream(testFile)) {
                    workbook.write(outputStream);
                }
            }

            Set<DataRow> dataRowSet = new HashSet<>();
            dataRowSet.add(new DataRow(null, 1,
                    new CompositeKey<>(randomObjectUid1, "t"), null));
            dataRowSet.add(new DataRow(null, 2,
                    new CompositeKey<>(randomObjectUid2, "t"), null));

            XlsxWrapper xlsx = new XlsxWrapper(testFile.getPath(), false);

            assertIterableEquals(dataRowSet, xlsx.getData(), "Коллекции не равны");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
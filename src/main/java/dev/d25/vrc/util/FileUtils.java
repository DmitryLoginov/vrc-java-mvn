package dev.d25.vrc.util;

import dev.d25.vrc.model.DataRow;
import dev.d25.vrc.model.FileWrapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FileUtils {
    public static void saveAsXlsx(FileWrapper file, String filePath, String lookupColumnName) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("result");

        Row header = sheet.createRow(0);
        for (int i = 0; i < file.getHeader().getOriginalData().length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(file.getHeader().getOriginalData()[i]);
        }

        Cell lookupHeaderCell = header.createCell(file.getHeader().getOriginalData().length);
        lookupHeaderCell.setCellValue(lookupColumnName);

        int i = 1, cols;
        for (DataRow row : file.getData()) {
            Row data = sheet.createRow(i);
            cols = row.getOriginalData().length;
            for (int j = 0; j < row.getOriginalData().length; j++) {
                Cell cell = data.createCell(j);
                cell.setCellValue(row.getOriginalData()[j]);
            }

            Cell lookupDataCell = data.createCell(cols);
            String lookupValue = row.getLookupValue();
            if (StringUtils.isNullOrEmpty(lookupValue)) {
                lookupDataCell.setCellValue("");
            } else {
                lookupDataCell.setCellValue(lookupValue);
            }

            i++;
        }

        FileOutputStream outputStream = new FileOutputStream(filePath);
        workbook.write(outputStream);
        workbook.close();
    }
}

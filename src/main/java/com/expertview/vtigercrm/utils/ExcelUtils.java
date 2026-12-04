package com.expertview.vtigercrm.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils {

    public static Object[][] getSheetData(String fileName, String sheetName) {
        try (InputStream is = ExcelUtils.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new RuntimeException("Excel file not found: " + fileName);
            }
            try (Workbook wb = new XSSFWorkbook(is)) {
                Sheet sheet = wb.getSheet(sheetName);
                if (sheet == null) {
                    throw new RuntimeException("Sheet not found: " + sheetName);
                }
                DataFormatter fmt = new DataFormatter();
                Row header = sheet.getRow(0);
                int cols = header.getLastCellNum();

                List<Object[]> rows = new ArrayList<>();
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    Map<String, String> data = new LinkedHashMap<>();
                    boolean empty = true;
                    for (int c = 0; c < cols; c++) {
                        String key = fmt.formatCellValue(header.getCell(c)).trim();
                        String val = fmt.formatCellValue(row.getCell(c)).trim();
                        if (!val.isEmpty()) {
                            empty = false;
                        }
                        data.put(key, val);
                    }
                    if (!empty) {
                        rows.add(new Object[] { data });
                    }
                }
                return rows.toArray(new Object[0][]);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read Excel: " + fileName, e);
        }
    }
}
package helper;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;


import java.text.SimpleDateFormat;
import java.util.Date;

public class ExcelLogger {
    private static Workbook workbook;
    private static Sheet sheet;
    private static String filePath;

    static {

        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Logs");

        // Header row
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Start Time");
        header.createCell(1).setCellValue("End Time");
        header.createCell(2).setCellValue("Duration");
        header.createCell(3).setCellValue("Dutation [s]");
        header.createCell(4).setCellValue("Last Value");
        header.createCell(5).setCellValue("First Value");
        header.createCell(6).setCellValue("Difference");
    }

    public static void logToExcel(String start, String end, String duration,long miliSeconds,
                                  double lastValue, double firstValue, double difference) {
        int rowCount = sheet.getLastRowNum() + 1;
        Row row = sheet.createRow(rowCount);

        row.createCell(0).setCellValue(start);
        row.createCell(1).setCellValue(end);
        row.createCell(2).setCellValue(duration);
        row.createCell(3).setCellValue(miliSeconds);
        row.createCell(4).setCellValue(lastValue);
        row.createCell(5).setCellValue(firstValue);
        row.createCell(6).setCellValue(difference);
    }

    public static void saveAndClose(String machine) {
        // Create unique filename with timestamp
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        filePath = "test-output/RawChunks/";

        // Create filename with machine name first, then timestamp
        String fileName = machine + ".xlsx";
        String fullPath = filePath + fileName;

        try (FileOutputStream fos = new FileOutputStream(fullPath)) {
            workbook.write(fos);
            workbook.close();
            System.out.println("Excel file created: " + fullPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

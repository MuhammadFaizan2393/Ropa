package helper;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExcelDistanceCorrector {

    // Helper method to create separator lines
    private static String createSeparator(int length) {
        StringBuilder separator = new StringBuilder();
        for (int i = 0; i < length; i++) {
            separator.append("-");
        }
        return separator.toString();
    }

    public static String execute_first_value_correction(String machine) {
//        String filename="";SN6J1831_20251118_150341
        String filePath = "test-output/RawChunks/";
        // Create filename with machine name first, then timestamp
        String filename = machine + ".xlsx";
        String inputFile = filePath + filename;
//        String inputFile = "src/test/resources/data/Chunks/"+filename+".xlsx";
        String outputReportFile = "test-output/CorrectedChunks/corrected_"+machine+".txt";
        String outputExcelFile = "test-output/CorrectedChunks/corrected_"+machine+".xlsx";

        try {
            List<DataRecord> records = readExcelFile(inputFile);
            correctAllDistances(records);
            generateComprehensiveReport(records, outputReportFile);
            generateCorrectedExcelFile(records, inputFile, outputExcelFile);

            System.out.println("Processing complete!");
            System.out.println("Report: " + outputReportFile);
            System.out.println("Corrected Excel: " + outputExcelFile);

        } catch (Exception e) {
            System.err.println("Error processing file: " + e.getMessage());
            e.printStackTrace();
        }
        return outputExcelFile;
    }

    private static List<DataRecord> readExcelFile(String filename) throws IOException {
        List<DataRecord> records = new ArrayList<>();

        try (FileInputStream file = new FileInputStream(filename);
             Workbook workbook = new XSSFWorkbook(file)) {

            Sheet sheet = workbook.getSheetAt(0); // First sheet

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    // Skip summary rows at the end
                    if (row.getCell(0) == null || getCellStringValue(row.getCell(0)).isEmpty()) {
                        continue;
                    }

                    String startTimeStr = getCellStringValue(row.getCell(0));
                    String endTimeStr = getCellStringValue(row.getCell(1));
                    int duration = (int) row.getCell(3).getNumericCellValue();
                    int lastValue = (int) row.getCell(4).getNumericCellValue();
                    int firstValue = (int) row.getCell(5).getNumericCellValue();
                    int difference = (int) row.getCell(6).getNumericCellValue();

                    LocalDateTime startTime = parseDateTime(startTimeStr);
                    LocalDateTime endTime = parseDateTime(endTimeStr);

                    records.add(new DataRecord(startTime, endTime, duration, lastValue, firstValue, difference));

                } catch (Exception e) {
                    System.err.println("Error parsing row " + i + ": " + e.getMessage());
                }
            }
        }

        return records;
    }

    private static void correctAllDistances(List<DataRecord> records) {
        for (int i = 0; i < records.size(); i++) {
            DataRecord current = records.get(i);

            // Case 1: Both values are 0
            if (current.lastValue == 0 && current.firstValue == 0) {
                current.correctedFirstValue = findPreviousValidLastValue(records, i);
                current.correctedDistance = 0;
                current.issueType = "BOTH_VALUES_ZERO";
                current.needsCorrection = true;

                // Case 2: First value is 0 but last value is not
            } else if (current.firstValue == 0 && current.lastValue != 0) {
                current.correctedFirstValue = findPreviousValidLastValue(records, i);
                current.correctedDistance = current.lastValue - current.correctedFirstValue;
                current.issueType = "FIRST_VALUE_ZERO";
                current.needsCorrection = true;

                // Case 3: Values are different but difference is 0 (calculation error)
            } else if (current.lastValue != current.firstValue && current.originalDifference == 0) {
                current.correctedFirstValue = current.firstValue;
                current.correctedDistance = current.lastValue - current.firstValue;
                current.issueType = "INCORRECT_DIFFERENCE_CALCULATION";
                current.needsCorrection = true;

                // Case 4: Normal record - no correction needed
            } else {
                current.correctedFirstValue = current.firstValue;
                current.correctedDistance = current.originalDifference;
                current.issueType = "CORRECT";
                current.needsCorrection = false;
            }
        }
    }

    private static int findPreviousValidLastValue(List<DataRecord> records, int currentIndex) {
        // Search backwards for the most recent non-zero lastValue
        for (int i = currentIndex - 1; i >= 0; i--) {
            DataRecord previous = records.get(i);
            if (previous.lastValue != 0) {
                return previous.lastValue;
            }
        }
        return 0; // Fallback if no valid previous value found
    }

    private static void generateComprehensiveReport(List<DataRecord> records, String outputFile) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {

            writer.println("COMPREHENSIVE DISTANCE CORRECTION REPORT");
            writer.println("=========================================");
            writer.println();

            // Calculate statistics
            int totalRecords = records.size();
            int correctedRecords = 0;
            double totalOriginalDistance = 0;
            double totalCorrectedDistance = 0;

            for (DataRecord record : records) {
                if (record.needsCorrection) correctedRecords++;
                totalOriginalDistance += record.originalDifference;
                totalCorrectedDistance += record.correctedDistance;
            }

            // Executive Summary
            writer.println("EXECUTIVE SUMMARY");
            writer.println("=================");
            writer.printf("Total records processed: %d%n", totalRecords);
            writer.printf("Records requiring correction: %d (%.1f%%)%n",
                    correctedRecords, (correctedRecords * 100.0 / totalRecords));
            writer.printf("Original total distance: %.2f meters%n", totalOriginalDistance);
            writer.printf("Corrected total distance: %.2f meters%n", totalCorrectedDistance);
            writer.printf("Distance adjustment: %.2f meters%n", totalCorrectedDistance - totalOriginalDistance);
            writer.printf("Original average distance per record: %.2f meters%n", totalOriginalDistance / totalRecords);
            writer.printf("Corrected average distance per record: %.2f meters%n", totalCorrectedDistance / totalRecords);
            writer.println();

            // Detailed corrected data
            writer.println("CORRECTED DATA (All Records)");
            writer.println("============================");
            writer.printf("%-12s %-12s %-8s %-10s %-10s %-8s %-10s %-8s %-10s%n",
                    "Start", "End", "Dur(s)", "LastVal", "FirstVal", "OrigDiff", "CorrFirst", "CorrDiff", "Status");
            writer.println(createSeparator(110));

            for (DataRecord record : records) {
                String status = record.needsCorrection ? "CORRECTED" : "OK";
                writer.printf("%-12s %-12s %-8d %-10d %-10d %-8d %-10d %-8d %-10s%n",
                        record.startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        record.endTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                        record.durationSeconds,
                        record.lastValue,
                        record.firstValue,
                        record.originalDifference,
                        record.correctedFirstValue,
                        record.correctedDistance,
                        status
                );
            }

            // Problem analysis by type
            writer.println();
            writer.println("DETAILED PROBLEM ANALYSIS");
            writer.println("========================");

            java.util.Map<String, List<DataRecord>> issuesByType = new java.util.HashMap<>();
            for (DataRecord record : records) {
                if (record.needsCorrection) {
                    issuesByType.computeIfAbsent(record.issueType, k -> new ArrayList<>()).add(record);
                }
            }

            for (String issueType : issuesByType.keySet()) {
                List<DataRecord> issueRecords = issuesByType.get(issueType);
                writer.println();
                writer.println(issueType + " (" + issueRecords.size() + " records):");
                writer.println(createSeparator(80));

                for (DataRecord record : issueRecords) {
                    writer.printf("  %s | Last: %d, First: %d, OrigDiff: %d, CorrFirst: %d, CorrDiff: %d%n",
                            record.startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                            record.lastValue,
                            record.firstValue,
                            record.originalDifference,
                            record.correctedFirstValue,
                            record.correctedDistance
                    );
                }
            }

            // Final recommendations
            writer.println();
            writer.println("RECOMMENDATIONS FOR DATA QUALITY");
            writer.println("================================");
            writer.println("1. Implement data validation to prevent zero values in sensor readings");
            writer.println("2. Add sanity checks for distance calculations");
            writer.println("3. Review data collection intervals for consistency");
            writer.println("4. Consider implementing real-time data quality monitoring");
            writer.println("5. Regular audit of distance calculations for accuracy");

        } catch (IOException e) {
            System.err.println("Error writing report: " + e.getMessage());
        }
    }

    private static void generateCorrectedExcelFile(List<DataRecord> records, String inputFile, String outputFile) throws IOException {
        try (FileInputStream inputStream = new FileInputStream(inputFile);
             Workbook workbook = new XSSFWorkbook(inputStream);
             FileOutputStream outputStream = new FileOutputStream(outputFile)) {

            Sheet originalSheet = workbook.getSheetAt(0);

            // Create a new sheet for corrected data
            Sheet correctedSheet = workbook.createSheet("Corrected Data");

            // Copy headers from original sheet
            Row originalHeaderRow = originalSheet.getRow(0);
            Row correctedHeaderRow = correctedSheet.createRow(0);
            copyRow(originalHeaderRow, correctedHeaderRow, workbook);

            // Add additional columns for corrected data
            int lastCellNum = originalHeaderRow.getLastCellNum();
            correctedHeaderRow.createCell(lastCellNum).setCellValue("Corrected First Value");
            correctedHeaderRow.createCell(lastCellNum + 1).setCellValue("Corrected Distance");
            correctedHeaderRow.createCell(lastCellNum + 2).setCellValue("Issue Type");
            correctedHeaderRow.createCell(lastCellNum + 3).setCellValue("Needs Correction");

            // Apply styling to headers
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i <= lastCellNum + 3; i++) {
                correctedHeaderRow.getCell(i).setCellStyle(headerStyle);
            }

            // Fill corrected data
            for (int i = 0; i < records.size(); i++) {
                DataRecord record = records.get(i);
                Row correctedRow = correctedSheet.createRow(i + 1);

                // Copy original data
                Row originalRow = originalSheet.getRow(i + 1);
                copyRow(originalRow, correctedRow, workbook);

                // Add corrected data columns
                int cellNum = originalRow.getLastCellNum();
                correctedRow.createCell(cellNum).setCellValue(record.correctedFirstValue);
                correctedRow.createCell(cellNum + 1).setCellValue(record.correctedDistance);
                correctedRow.createCell(cellNum + 2).setCellValue(record.issueType);
                correctedRow.createCell(cellNum + 3).setCellValue(record.needsCorrection ? "YES" : "NO");

                // Apply color coding for corrected rows
                if (record.needsCorrection) {
                    CellStyle correctedStyle = createCorrectedRowStyle(workbook);
                    for (int j = 0; j <= cellNum + 3; j++) {
                        correctedRow.getCell(j).setCellStyle(correctedStyle);
                    }
                }
            }

            // Auto-size columns for better readability
            for (int i = 0; i <= correctedHeaderRow.getLastCellNum(); i++) {
                correctedSheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
        }
    }

    //This method is for the 1 Excel output with 1 sheet
//    private static void generateCorrectedExcelFile(List<DataRecord> records,
//                                               String inputFile,
//                                               String outputFile) throws IOException {
//
//    Workbook workbook = new XSSFWorkbook();   // NEW workbook (not loading input)
//    Sheet sheet = workbook.createSheet("Corrected Data");
//
//    // Header row
//    Row headerRow = sheet.createRow(0);
//
//    String[] headers = {
//            "Start Time", "End Time", "Duration (s)",
//            "Last Value", "First Value", "Original Difference",
//            "Corrected First Value", "Corrected Distance",
//            "Issue Type", "Needs Correction"
//    };
//
//    CellStyle headerStyle = createHeaderStyle(workbook);
//
//    for (int i = 0; i < headers.length; i++) {
//        Cell cell = headerRow.createCell(i);
//        cell.setCellValue(headers[i]);
//        cell.setCellStyle(headerStyle);
//    }
//
//    // Fill rows
//    for (int i = 0; i < records.size(); i++) {
//        DataRecord r = records.get(i);
//        Row row = sheet.createRow(i + 1);
//
//        row.createCell(0).setCellValue(r.startTime.toString());
//        row.createCell(1).setCellValue(r.endTime.toString());
//        row.createCell(2).setCellValue(r.durationSeconds);
//
//        row.createCell(3).setCellValue(r.lastValue);
//        row.createCell(4).setCellValue(r.firstValue);
//        row.createCell(5).setCellValue(r.originalDifference);
//
//        row.createCell(6).setCellValue(r.correctedFirstValue);
//        row.createCell(7).setCellValue(r.correctedDistance);
//        row.createCell(8).setCellValue(r.issueType);
//        row.createCell(9).setCellValue(r.needsCorrection ? "YES" : "NO");
//    }
//
//    // Auto-size columns
//    for (int i = 0; i < headers.length; i++) {
//        sheet.autoSizeColumn(i);
//    }
//
//    // Save file
//    try (FileOutputStream out = new FileOutputStream(outputFile)) {
//        workbook.write(out);
//    }
//
//    workbook.close();
//}

    private static void copyRow(Row sourceRow, Row targetRow, Workbook workbook) {
        if (sourceRow == null) return;

        for (int i = 0; i < sourceRow.getLastCellNum(); i++) {
            Cell sourceCell = sourceRow.getCell(i);
            Cell targetCell = targetRow.createCell(i);

            if (sourceCell != null) {
                // Copy cell style
                CellStyle newStyle = workbook.createCellStyle();
                newStyle.cloneStyleFrom(sourceCell.getCellStyle());
                targetCell.setCellStyle(newStyle);

                // Copy cell value based on cell type
                switch (sourceCell.getCellType()) {
                    case STRING:
                        targetCell.setCellValue(sourceCell.getStringCellValue());
                        break;
                    case NUMERIC:
                        if (DateUtil.isCellDateFormatted(sourceCell)) {
                            targetCell.setCellValue(sourceCell.getDateCellValue());
                        } else {
                            targetCell.setCellValue(sourceCell.getNumericCellValue());
                        }
                        break;
                    case BOOLEAN:
                        targetCell.setCellValue(sourceCell.getBooleanCellValue());
                        break;
                    case FORMULA:
                        targetCell.setCellFormula(sourceCell.getCellFormula());
                        break;
                    default:
                        targetCell.setCellValue("");
                }
            }
        }
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createCorrectedRowStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((int) cell.getNumericCellValue());
                }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }

    private static LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr.replace(" ", "T"));
        } catch (Exception e) {
            System.err.println("Error parsing datetime: " + dateTimeStr);
            return LocalDateTime.now();
        }
    }

    static class DataRecord {
        LocalDateTime startTime;
        LocalDateTime endTime;
        int durationSeconds;
        int lastValue;
        int firstValue;
        int originalDifference;
        int correctedFirstValue;
        int correctedDistance;
        String issueType;
        boolean needsCorrection;

        public DataRecord(LocalDateTime startTime, LocalDateTime endTime,
                          int durationSeconds, int lastValue, int firstValue, int originalDifference) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.durationSeconds = durationSeconds;
            this.lastValue = lastValue;
            this.firstValue = firstValue;
            this.originalDifference = originalDifference;
        }
    }
}
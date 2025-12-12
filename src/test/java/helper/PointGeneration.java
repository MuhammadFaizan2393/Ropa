package helper;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PointGeneration {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    //    public static void main(String[] args){
    public static void main(String[] args) {
        String machine_name="6J1831";
        System.out.println("=== Half Hourly Data Processor ===");
//        String machine_name="corrected_SN6J1831_20251118_150341";
        String inputFile = "test-output/TestCorrection/corrected_SN6J1831.xlsx";
//        String inputFile = "test-output/CorrectedChunks/"+machine_name+".xlsx";
//        String inputFile = file_path;
        String outputFile = "test-output/TestCorrection/halfhourly_"+machine_name+".xlsx";
        String finaloutputFile = "test-output/TestCorrection/Summary/Summary_halfhourly_"+machine_name+".xlsx";

        System.out.println("Using files:");
        System.out.println("Input: " + inputFile);
        System.out.println("Output: " + outputFile);

        try {
            processExcelFile(inputFile, outputFile);
            System.out.println("Processing completed successfully!");
        } catch (Exception e) {
            System.err.println("Error processing files: " + e.getMessage());
            e.printStackTrace();
        }

        HalfHourlyDataSummaryProcessors.execute(outputFile,finaloutputFile);
    }

    public static void processExcelFile(String inputFilePath, String outputFilePath) throws IOException {
        System.out.println("Reading data from: " + inputFilePath);
        List<DataRecord> records = readExcelData(inputFilePath);
        System.out.println("Found " + records.size() + " data records");

        System.out.println("Splitting intervals at half-hour boundaries...");
        List<DataRecord> processedRecords = splitIntervalsAtHalfHours(records);
        System.out.println("Created " + processedRecords.size() + " records after splitting");

        System.out.println("Writing output to: " + outputFilePath);
        writeExcelOutput(inputFilePath, outputFilePath, processedRecords);
        System.out.println("Output file created successfully!");
    }
//Previous Mehtod - With out specific Sheet
//    private static List<DataRecord> readExcelData(String filePath) throws IOException {
//        List<DataRecord> records = new ArrayList<>();
//        org.apache.poi.openxml4j.util.ZipSecureFile.setMinInflateRatio(0.0);
//        try (FileInputStream fis = new FileInputStream(filePath);
//             Workbook workbook = new XSSFWorkbook(fis)) {
//
//            Sheet sheet = workbook.getSheetAt(0);
//            System.out.println("Processing sheet: " + sheet.getSheetName());
//
//            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//                Row row = sheet.getRow(i);
//                if (row == null) continue;
//
//                if (row.getCell(0) == null || getCellStringValue(row.getCell(0)).isEmpty()) {
//                    continue;
//                }
//
//                DataRecord record = parseDataRecord(row);
//                if (record.startTime != null && record.endTime != null) {
//                    record.isVirtual = false; // original record
//                    records.add(record);
//                }
//            }
//        }
//        return records;
//    }
    private static List<DataRecord> readExcelData(String filePath) throws IOException {
        List<DataRecord> records = new ArrayList<>();
        org.apache.poi.openxml4j.util.ZipSecureFile.setMinInflateRatio(0.0);

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            // ⭐ Read by sheet name instead of index
            Sheet sheet = workbook.getSheet("Corrected Data");
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet named 'Corrected Data' not found in file: " + filePath);
            }

            System.out.println("Processing sheet: " + sheet.getSheetName());

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                if (row.getCell(0) == null || getCellStringValue(row.getCell(0)).isEmpty()) {
                    continue;
                }

                DataRecord record = parseDataRecord(row);
                if (record.startTime != null && record.endTime != null) {
                    record.isVirtual = false; // original record
                    records.add(record);
                }
            }
        }
        return records;
    }

    private static DataRecord parseDataRecord(Row row) {
        DataRecord record = new DataRecord();
        try {
            record.startTime = parseTimestamp(getCellStringValue(row.getCell(0)));
            record.endTime = parseTimestamp(getCellStringValue(row.getCell(1)));
            record.durationMs = getCellNumericValue(row.getCell(3));
            record.lastValue = getCellNumericValue(row.getCell(4));
            record.firstValue = getCellNumericValue(row.getCell(5));
            record.difference = getCellNumericValue(row.getCell(6));
            record.correctedFirstValue = getCellNumericValue(row.getCell(7));
            record.correctedDistance = getCellNumericValue(row.getCell(8));
            record.issueType = getCellStringValue(row.getCell(9));
            record.needsCorrection = row.getCell(10) != null ? getCellStringValue(row.getCell(10)) : "";
        } catch (Exception e) {
            System.err.println("Error parsing row " + row.getRowNum() + ": " + e.getMessage());
        }
        return record;
    }

    private static List<DataRecord> splitIntervalsAtHalfHours(List<DataRecord> originalRecords) {
        List<DataRecord> processedRecords = new ArrayList<>();
        for (DataRecord record : originalRecords) {
            List<DataRecord> splitRecords = splitRecordAtHalfHours(record);
            processedRecords.addAll(splitRecords);
        }
        return processedRecords;
    }

    private static List<DataRecord> splitRecordAtHalfHours(DataRecord originalRecord) {
        List<DataRecord> splitRecords = new ArrayList<>();

        LocalDateTime start = originalRecord.startTime;
        LocalDateTime end = originalRecord.endTime;

        List<LocalDateTime> halfHourTimestamps = getHalfHourTimestampsInInterval(start, end);

        if (halfHourTimestamps.isEmpty()) {
            originalRecord.isVirtual = false;
            splitRecords.add(originalRecord);
            return splitRecords;
        }

        List<TimeDistancePoint> timeline = createRecordTimeline(originalRecord);

        LocalDateTime currentStart = start;
        for (LocalDateTime halfHour : halfHourTimestamps) {
            DataRecord splitRecord = createSplitRecord(originalRecord, currentStart, halfHour, timeline);
            splitRecord.isVirtual = true;
            splitRecords.add(splitRecord);
            currentStart = halfHour;
        }

        DataRecord finalRecord = createSplitRecord(originalRecord, currentStart, end, timeline);
        finalRecord.isVirtual = true;
        splitRecords.add(finalRecord);

        return splitRecords;
    }

    private static List<LocalDateTime> getHalfHourTimestampsInInterval(LocalDateTime start, LocalDateTime end) {
        List<LocalDateTime> halfHours = new ArrayList<>();
        LocalDateTime firstHalfHour = start.truncatedTo(ChronoUnit.HOURS);
        if (start.getMinute() >= 30) {
            firstHalfHour = firstHalfHour.plusHours(1);
        } else {
            firstHalfHour = firstHalfHour.plusMinutes(30);
        }
        LocalDateTime currentHalfHour = firstHalfHour;
        while (currentHalfHour.isBefore(end)) {
            halfHours.add(currentHalfHour);
            currentHalfHour = currentHalfHour.plusMinutes(30);
        }
        return halfHours;
    }

    private static List<TimeDistancePoint> createRecordTimeline(DataRecord record) {
        List<TimeDistancePoint> timeline = new ArrayList<>();
        timeline.add(new TimeDistancePoint(record.startTime, 0));
        timeline.add(new TimeDistancePoint(record.endTime, record.correctedDistance));
        return timeline;
    }

    private static DataRecord createSplitRecord(DataRecord original, LocalDateTime splitStart, LocalDateTime splitEnd,
                                                List<TimeDistancePoint> timeline) {
        DataRecord splitRecord = new DataRecord();
        splitRecord.startTime = splitStart;
        splitRecord.endTime = splitEnd;
        splitRecord.durationMs = ChronoUnit.MILLIS.between(splitStart, splitEnd);

        double startDistance = interpolateDistance(timeline, splitStart);
        double endDistance = interpolateDistance(timeline, splitEnd);
        double splitDistance = endDistance - startDistance;

        double totalDuration = ChronoUnit.MILLIS.between(original.startTime, original.endTime);
        double fractionStart = totalDuration > 0 ? (double) ChronoUnit.MILLIS.between(original.startTime, splitStart) / totalDuration : 0;
        double fractionEnd = totalDuration > 0 ? (double) ChronoUnit.MILLIS.between(original.startTime, splitEnd) / totalDuration : 0;

        if (original.firstValue != 0 && original.lastValue != 0) {
            splitRecord.firstValue = interpolateValue(original.firstValue, original.lastValue, fractionStart);
            splitRecord.lastValue = interpolateValue(original.firstValue, original.lastValue, fractionEnd);
        } else {
            splitRecord.firstValue = 0;
            splitRecord.lastValue = 0;
        }

        splitRecord.difference = splitRecord.lastValue - splitRecord.firstValue;
        splitRecord.correctedFirstValue = original.correctedFirstValue;
        splitRecord.correctedDistance = splitDistance;
        splitRecord.issueType = original.issueType;
        splitRecord.needsCorrection = original.needsCorrection;
        return splitRecord;
    }

    private static double interpolateDistance(List<TimeDistancePoint> timeline, LocalDateTime targetTime) {
        if (timeline.isEmpty()) return 0;
        if (targetTime.isBefore(timeline.get(0).time)) return 0;
        if (targetTime.isAfter(timeline.get(timeline.size() - 1).time))
            return timeline.get(timeline.size() - 1).distance;

        for (int i = 0; i < timeline.size() - 1; i++) {
            TimeDistancePoint point1 = timeline.get(i);
            TimeDistancePoint point2 = timeline.get(i + 1);
            if ((targetTime.isEqual(point1.time) || targetTime.isAfter(point1.time)) &&
                    (targetTime.isBefore(point2.time) || targetTime.isEqual(point2.time))) {

                long totalMillis = ChronoUnit.MILLIS.between(point1.time, point2.time);
                long elapsedMillis = ChronoUnit.MILLIS.between(point1.time, targetTime);
                if (totalMillis == 0) return point1.distance;

                double fraction = (double) elapsedMillis / totalMillis;
                return point1.distance + fraction * (point2.distance - point1.distance);
            }
        }
        return timeline.get(timeline.size() - 1).distance;
    }

    private static double interpolateValue(double startValue, double endValue, double fraction) {
        return startValue + fraction * (endValue - startValue);
    }

    private static void writeExcelOutput(String inputPath, String outputPath,
                                         List<DataRecord> processedRecords) throws IOException {

        try (FileInputStream fis = new FileInputStream(inputPath);
             Workbook workbook = new XSSFWorkbook(fis);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            Sheet originalSheet = workbook.getSheetAt(0);
            Sheet newSheet = workbook.createSheet("Data Half Hourly Split");

            Row headerRow = originalSheet.getRow(0);
            Row newHeaderRow = newSheet.createRow(0);
            copyRow(headerRow, newHeaderRow, workbook);

            int rowNum = 1;

            for (DataRecord record : processedRecords) {
                Row row = newSheet.createRow(rowNum++);
                writeDataRecordToRow(record, row, workbook);
            }

            copySummaryRows(originalSheet, newSheet, workbook, rowNum);

            for (int i = 0; i < newHeaderRow.getLastCellNum(); i++) {
                newSheet.autoSizeColumn(i);
            }

            workbook.write(fos);
        }
    }

    private static void copySummaryRows(Sheet sourceSheet, Sheet targetSheet, Workbook workbook, int startRow) {
        int lastSourceRow = sourceSheet.getLastRowNum();
        int targetRowNum = startRow;

        for (int i = sourceSheet.getFirstRowNum(); i <= lastSourceRow; i++) {
            Row sourceRow = sourceSheet.getRow(i);
            if (sourceRow == null) continue;

            boolean isSummaryRow = false;
            for (Cell cell : sourceRow) {
                String cellValue = getCellStringValue(cell).toLowerCase();
                if (cellValue.contains("machine") || cellValue.contains("dated") ||
                        cellValue.contains("harvesting") || cellValue.contains("mili seconds")) {
                    isSummaryRow = true;
                    break;
                }
            }

            if (isSummaryRow) {
                Row targetRow = targetSheet.createRow(targetRowNum++);
                copyRow(sourceRow, targetRow, workbook);
            }
        }
    }

    private static void copyRow(Row source, Row target, Workbook workbook) {
        for (int i = 0; i < source.getLastCellNum(); i++) {
            Cell sourceCell = source.getCell(i);
            if (sourceCell == null) continue;

            Cell targetCell = target.createCell(i);
            CellStyle newStyle = workbook.createCellStyle();
            newStyle.cloneStyleFrom(sourceCell.getCellStyle());
            targetCell.setCellStyle(newStyle);

            switch (sourceCell.getCellType()) {
                case STRING:
                    targetCell.setCellValue(sourceCell.getStringCellValue());
                    break;
                case NUMERIC:
                    targetCell.setCellValue(sourceCell.getNumericCellValue());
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

    private static void writeDataRecordToRow(DataRecord record, Row row, Workbook workbook) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

        createCell(row, 0, record.startTime.format(formatter));
        createCell(row, 1, record.endTime.format(formatter));

        long durationMsLong = (long) record.durationMs;
        long seconds = durationMsLong / 1000;
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        long nanoseconds = (durationMsLong % 1000) * 1000000L;
        String durationStr = String.format("%d minutes, %d seconds, %d nanoseconds",
                minutes, remainingSeconds, nanoseconds);

        createCell(row, 2, durationStr);
        createCell(row, 3, record.durationMs);
        createCell(row, 4, record.lastValue);
        createCell(row, 5, record.firstValue);
        createCell(row, 6, record.difference);
        createCell(row, 7, record.correctedFirstValue);
        createCell(row, 8, record.correctedDistance);
        createCell(row, 9, record.issueType);
        createCell(row, 10, record.needsCorrection);

        // 🎨 Highlight virtual records in light yellow
        if (record.isVirtual) {
            CellStyle virtualStyle = workbook.createCellStyle();
            virtualStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            virtualStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i <= 10; i++) {
                Cell cell = row.getCell(i);
                if (cell != null) cell.setCellStyle(virtualStyle);
            }
        }
    }

    private static void createCell(Row row, int column, String value) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
    }

    private static void createCell(Row row, int column, double value) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double num = cell.getNumericCellValue();
                    if (num == (long) num) return String.valueOf((long) num);
                    else return String.valueOf(num);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                switch (cell.getCachedFormulaResultType()) {
                    case STRING: return cell.getStringCellValue();
                    case NUMERIC: return String.valueOf(cell.getNumericCellValue());
                    case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
                    default: return cell.getCellFormula();
                }
            default:
                return "";
        }
    }

    private static double getCellNumericValue(Cell cell) {
        if (cell == null) return 0;
        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                try { return Double.parseDouble(cell.getStringCellValue().trim()); }
                catch (NumberFormatException e) { return 0; }
            case FORMULA:
                try { return cell.getNumericCellValue(); }
                catch (Exception e) { return 0; }
            default:
                return 0;
        }
    }

    private static LocalDateTime parseTimestamp(String timestampStr) {
        if (timestampStr == null || timestampStr.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(timestampStr.trim(), TIMESTAMP_FORMATTER);
        } catch (Exception e) {
            try {
                if (timestampStr.contains("T")) {
                    return LocalDateTime.parse(timestampStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                } else {
                    return LocalDateTime.parse(timestampStr.trim() + ".000", TIMESTAMP_FORMATTER);
                }
            } catch (Exception e2) {
                System.err.println("Failed to parse timestamp: " + timestampStr);
                return null;
            }
        }
    }

    static class DataRecord {
        LocalDateTime startTime;
        LocalDateTime endTime;
        double durationMs;
        double lastValue;
        double firstValue;
        double difference;
        double correctedFirstValue;
        double correctedDistance;
        String issueType;
        String needsCorrection;
        boolean isVirtual = false; // NEW FIELD
    }

    static class TimeDistancePoint {
        LocalDateTime time;
        double distance;
        TimeDistancePoint(LocalDateTime time, double distance) {
            this.time = time;
            this.distance = distance;
        }
    }
}

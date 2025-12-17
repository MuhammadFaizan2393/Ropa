package helper;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HalfHourlyDataSummaryProcessors {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
    private static final DateTimeFormatter HALF_HOUR_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void execute(String input_File,String output_File) {
        System.out.println("=== Half Hourly Data Processor ===");
//        String inputFile = "test-output/CorrectedChunks/6H1564.xlsx";
//        String outputFile = "test-output/CorrectedChunks/halfhourlys_s6H1564.xlsx";
        String inputFile = input_File;
        String outputFile =output_File;
//        if (args.length < 2) {
            System.out.println("Usage: java HalfHourlyDataProcessor <inputFile> <outputFile>");
            System.out.println("Example: java HalfHourlyDataProcessor corrected_20251009_SN6L1987.xlsx output_with_halfhourly.xlsx");

            // For testing with default files
//            String inputFile = "test-output/CorrectedChunks/halfhourly_6H1564.xlsx";


            System.out.println("Using default files:");
            System.out.println("Input: " + inputFile);
            System.out.println("Output: " + outputFile);

            try {
                processExcelFile(inputFile, outputFile);
                System.out.println("Processing completed successfully!");
            } catch (Exception e) {
                System.err.println("Error processing files: " + e.getMessage());
                e.printStackTrace();
//            }
//        } else {
//            String inputFile = args[0];
//            String outputFile = args[1];
//
//            try {
//                processExcelFile(inputFile, outputFile);
//                System.out.println("Processing completed successfully!");
//                System.out.println("Output file: " + outputFile);
//            } catch (Exception e) {
//                System.err.println("Error processing files: " + e.getMessage());
//                e.printStackTrace();
//            }
        }
    }

    public static void processExcelFile(String inputFilePath, String outputFilePath) throws IOException {
        System.out.println("Reading data from: " + inputFilePath);
        List<DataRecord> records = readExcelData(inputFilePath);
        System.out.println("Found " + records.size() + " data records");

        System.out.println("Splitting intervals at half-hour boundaries...");
        List<DataRecord> processedRecords = splitIntervalsAtHalfHours(records);
        System.out.println("Created " + processedRecords.size() + " records after splitting");

        System.out.println("Calculating half-hourly summaries...");
        List<HalfHourSummary> halfHourSummaries = calculateHalfHourSummaries(processedRecords);
        System.out.println("Created " + halfHourSummaries.size() + " half-hourly summaries");

        System.out.println("Writing output to: " + outputFilePath);
        writeExcelOutput(inputFilePath, outputFilePath, processedRecords, halfHourSummaries);
        System.out.println("Output file created successfully!");

        // Print summary statistics
        printSummaryStatistics(processedRecords, halfHourSummaries);
    }

    private static List<DataRecord> readExcelData(String filePath) throws IOException {
        List<DataRecord> records = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // First sheet
            System.out.println("Processing sheet: " + sheet.getSheetName());

            for (int i = 1; i <= sheet.getLastRowNum(); i++) { // Skip header row
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Skip summary rows that don't have proper timestamps
                if (row.getCell(0) == null || getCellStringValue(row.getCell(0)).isEmpty()) {
                    continue;
                }

                DataRecord record = parseDataRecord(row);
                if (record.startTime != null && record.endTime != null) {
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
        if (originalRecords.isEmpty()) return new ArrayList<>();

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

        // Get all half-hour timestamps within this interval
        List<LocalDateTime> halfHourTimestamps = getHalfHourTimestampsInInterval(start, end);

        if (halfHourTimestamps.isEmpty()) {
            // No half-hour boundaries within this interval, keep original
            splitRecords.add(originalRecord);
            return splitRecords;
        }

        // Create cumulative timeline for interpolation
        List<TimeDistancePoint> timeline = createRecordTimeline(originalRecord);

        LocalDateTime currentStart = start;

        for (LocalDateTime halfHour : halfHourTimestamps) {
            // Create record from currentStart to halfHour
            DataRecord splitRecord = createSplitRecord(originalRecord, currentStart, halfHour, timeline);
            splitRecords.add(splitRecord);
            currentStart = halfHour;
        }

        // Add the final segment from last half-hour to end
        DataRecord finalRecord = createSplitRecord(originalRecord, currentStart, end, timeline);
        splitRecords.add(finalRecord);

        return splitRecords;
    }

    private static List<LocalDateTime> getHalfHourTimestampsInInterval(LocalDateTime start, LocalDateTime end) {
        List<LocalDateTime> halfHours = new ArrayList<>();

        // Find first half-hour after start
        LocalDateTime firstHalfHour = start.truncatedTo(ChronoUnit.HOURS);
        if (start.getMinute() >= 30) {
            firstHalfHour = firstHalfHour.plusHours(1);
        } else {
            firstHalfHour = firstHalfHour.plusMinutes(30);
        }

        // Add all half-hours within the interval
        LocalDateTime currentHalfHour = firstHalfHour;
        while (currentHalfHour.isBefore(end)) {
            halfHours.add(currentHalfHour);
            currentHalfHour = currentHalfHour.plusMinutes(30);
        }

        return halfHours;
    }

    private static List<TimeDistancePoint> createRecordTimeline(DataRecord record) {
        List<TimeDistancePoint> timeline = new ArrayList<>();

        // For a single record, we assume linear progression from start to end
        timeline.add(new TimeDistancePoint(record.startTime, 0)); // Start with 0 relative distance
        timeline.add(new TimeDistancePoint(record.endTime, record.correctedDistance)); // End with full distance

        return timeline;
    }

    private static DataRecord createSplitRecord(DataRecord original, LocalDateTime splitStart, LocalDateTime splitEnd,
                                                List<TimeDistancePoint> timeline) {
        DataRecord splitRecord = new DataRecord();
        splitRecord.startTime = splitStart;
        splitRecord.endTime = splitEnd;

        // Calculate duration in milliseconds
        long durationMs = ChronoUnit.MILLIS.between(splitStart, splitEnd);
        splitRecord.durationMs = durationMs;

        // Calculate interpolated values using the timeline
        double startDistance = interpolateDistance(timeline, splitStart);
        double endDistance = interpolateDistance(timeline, splitEnd);
        double splitDistance = endDistance - startDistance;

        // For values that should be interpolated linearly
        double totalDuration = ChronoUnit.MILLIS.between(original.startTime, original.endTime);
        double fractionStart = totalDuration > 0 ? (double) ChronoUnit.MILLIS.between(original.startTime, splitStart) / totalDuration : 0;
        double fractionEnd = totalDuration > 0 ? (double) ChronoUnit.MILLIS.between(original.startTime, splitEnd) / totalDuration : 0;

        // Interpolate firstValue and lastValue
        if (original.firstValue != 0 && original.lastValue != 0) {
            splitRecord.firstValue = interpolateValue(original.firstValue, original.lastValue, fractionStart);
            splitRecord.lastValue = interpolateValue(original.firstValue, original.lastValue, fractionEnd);
        } else {
            // Handle zero values
            splitRecord.firstValue = 0;
            splitRecord.lastValue = 0;
        }

        splitRecord.difference = splitRecord.lastValue - splitRecord.firstValue;
        splitRecord.correctedFirstValue = original.correctedFirstValue; // Keep original corrected first value
        splitRecord.correctedDistance = splitDistance;
        splitRecord.issueType = original.issueType;
        splitRecord.needsCorrection = original.needsCorrection;

        return splitRecord;
    }

    private static double interpolateDistance(List<TimeDistancePoint> timeline, LocalDateTime targetTime) {
        if (timeline.isEmpty()) return 0;

        // If before first data point, return 0
        if (targetTime.isBefore(timeline.get(0).time)) {
            return 0;
        }

        // If after last data point, return last distance
        if (targetTime.isAfter(timeline.get(timeline.size() - 1).time)) {
            return timeline.get(timeline.size() - 1).distance;
        }

        // Find the two points to interpolate between
        for (int i = 0; i < timeline.size() - 1; i++) {
            TimeDistancePoint point1 = timeline.get(i);
            TimeDistancePoint point2 = timeline.get(i + 1);

            if ((targetTime.isEqual(point1.time) || targetTime.isAfter(point1.time)) &&
                    (targetTime.isEqual(point2.time) || targetTime.isBefore(point2.time))) {

                // Linear interpolation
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

    // NEW METHOD: Calculate half-hourly summaries
    private static List<HalfHourSummary> calculateHalfHourSummaries(List<DataRecord> records) {
        if (records.isEmpty()) return new ArrayList<>();

        Map<String, HalfHourSummary> summaryMap = new LinkedHashMap<>();

        // Get the date range from the data
        LocalDateTime firstTime = records.get(0).startTime;
        LocalDateTime lastTime = records.get(records.size() - 1).endTime;

        // Generate all half-hour intervals for the day
        LocalDateTime currentInterval = firstTime.truncatedTo(ChronoUnit.HOURS);
        if (firstTime.getMinute() >= 30) {
            currentInterval = currentInterval.plusMinutes(30);
        }

        while (currentInterval.isBefore(lastTime) || currentInterval.equals(lastTime)) {
            String intervalKey = currentInterval.format(HALF_HOUR_FORMATTER);
            LocalDateTime intervalEnd = currentInterval.plusMinutes(30);

            HalfHourSummary summary = new HalfHourSummary();
            summary.intervalStart = currentInterval;
            summary.intervalEnd = intervalEnd;
            summary.totalDistance = 0;
            summary.totalTimeMs = 0;
            summary.recordCount = 0;

            summaryMap.put(intervalKey, summary);
            currentInterval = currentInterval.plusMinutes(30);
        }

        // Calculate totals for each half-hour interval
        for (DataRecord record : records) {
            LocalDateTime recordStart = record.startTime;
            LocalDateTime recordEnd = record.endTime;

            LocalDateTime currentHalfHour = recordStart.truncatedTo(ChronoUnit.HOURS);
            if (recordStart.getMinute() >= 30) {
                currentHalfHour = currentHalfHour.plusMinutes(30);
            }

            while (currentHalfHour.isBefore(recordEnd) || currentHalfHour.equals(recordEnd)) {
                String intervalKey = currentHalfHour.format(HALF_HOUR_FORMATTER);
                HalfHourSummary summary = summaryMap.get(intervalKey);

                if (summary != null) {
                    // Calculate how much of this record falls into this half-hour
                    LocalDateTime intervalStart = summary.intervalStart;
                    LocalDateTime intervalEnd = summary.intervalEnd;

                    LocalDateTime overlapStart = recordStart.isAfter(intervalStart) ? recordStart : intervalStart;
                    LocalDateTime overlapEnd = recordEnd.isBefore(intervalEnd) ? recordEnd : intervalEnd;

                    if (overlapStart.isBefore(overlapEnd)) {
                        // Calculate the fraction of distance in this interval
                        double totalRecordTime = ChronoUnit.MILLIS.between(recordStart, recordEnd);
                        double overlapTime = ChronoUnit.MILLIS.between(overlapStart, overlapEnd);

                        if (totalRecordTime > 0) {
                            double fraction = overlapTime / totalRecordTime;
                            summary.totalDistance += record.correctedDistance * fraction;
                            summary.totalTimeMs += overlapTime;
                            summary.recordCount++;
                        }
                    }
                }

                currentHalfHour = currentHalfHour.plusMinutes(30);
            }
        }

        return new ArrayList<>(summaryMap.values());
    }

    private static void writeExcelOutput(String inputPath, String outputPath,
                                         List<DataRecord> processedRecords,
                                         List<HalfHourSummary> halfHourSummaries) throws IOException {

        try (FileInputStream fis = new FileInputStream(inputPath);
             Workbook workbook = new XSSFWorkbook(fis);
             FileOutputStream fos = new FileOutputStream(outputPath)) {

            Sheet originalSheet = workbook.getSheetAt(0);

            // Create main data sheet
            Sheet dataSheet = workbook.createSheet("Data With Half Hourly Split");
            writeDataSheet(dataSheet, originalSheet, processedRecords, workbook);

            // Create summary sheet
            Sheet summarySheet = workbook.createSheet("Half Hourly Summary");
            writeSummarySheet(summarySheet, halfHourSummaries, workbook);

            workbook.write(fos);
        }
    }

    private static void writeDataSheet(Sheet dataSheet, Sheet originalSheet,
                                       List<DataRecord> processedRecords, Workbook workbook) {

        // Copy header row
        Row headerRow = originalSheet.getRow(0);
        Row newHeaderRow = dataSheet.createRow(0);
        copyRow(headerRow, newHeaderRow, workbook);

        int rowNum = 1;

        // Write all processed records to the new sheet
        for (DataRecord record : processedRecords) {
            Row row = dataSheet.createRow(rowNum++);
            writeDataRecordToRow(record, row, workbook);
        }

        // Copy summary rows from original sheet
        copySummaryRows(originalSheet, dataSheet, workbook, rowNum);

        // Auto-size columns for better readability
        for (int i = 0; i < newHeaderRow.getLastCellNum(); i++) {
            dataSheet.autoSizeColumn(i);
        }
    }


    private static void writeSummarySheet(Sheet summarySheet, List<HalfHourSummary> summaries, Workbook workbook) {
        // Create header row for summary sheet
        Row headerRow = summarySheet.createRow(0);
        String[] headers = {"Half Hour Interval", "Total Distance (m)", "Total Time (HH:MM:SS)", "Record Count"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);

            // Style the header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;

        // Write summary data
        for (HalfHourSummary summary : summaries) {
            if (summary.totalDistance > 0 || summary.totalTimeMs > 0) { // Only show intervals with data
                Row row = summarySheet.createRow(rowNum++);

                // Interval
                String intervalStr = summary.intervalStart.format(HALF_HOUR_FORMATTER) + " - " +
                        summary.intervalEnd.format(HALF_HOUR_FORMATTER);
                row.createCell(0).setCellValue(intervalStr);

                // Total Distance
                row.createCell(1).setCellValue(summary.totalDistance);

                // Total Time formatted as HH:MM:SS
                long totalSeconds = summary.totalTimeMs / 1000;
                long hours = totalSeconds / 3600;
                long minutes = (totalSeconds % 3600) / 60;
                long seconds = totalSeconds % 60;
                String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                row.createCell(2).setCellValue(timeStr);

                // Record Count
                row.createCell(3).setCellValue(summary.recordCount);
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            summarySheet.autoSizeColumn(i);
        }
    }

    // NEW METHOD: Print summary statistics
    private static void printSummaryStatistics(List<DataRecord> records, List<HalfHourSummary> summaries) {
        System.out.println("\n=== SUMMARY STATISTICS ===");

        // Calculate overall totals
        double totalDistance = records.stream().mapToDouble(r -> r.correctedDistance).sum();
        long totalTimeMs = records.stream().mapToLong(r -> (long) r.durationMs).sum();

        System.out.printf("Overall Total Distance: %.3f meters%n", totalDistance);
        System.out.printf("Overall Total Time: %s%n", formatDuration(totalTimeMs));
        System.out.printf("Number of Records: %d%n", records.size());

        System.out.println("\nHalf-Hourly Summaries:");
        for (HalfHourSummary summary : summaries) {
            if (summary.totalDistance > 0) {
                String interval = summary.intervalStart.format(HALF_HOUR_FORMATTER) + " - " +
                        summary.intervalEnd.format(HALF_HOUR_FORMATTER);
                System.out.printf("  %s: %.3f meters, %s, %d records%n",
                        interval, summary.totalDistance, formatDuration(summary.totalTimeMs), summary.recordCount);
            }
        }

        // Verify that half-hourly summaries match overall totals
        double summaryTotalDistance = summaries.stream().mapToDouble(s -> s.totalDistance).sum();
        long summaryTotalTime = summaries.stream().mapToLong(s -> s.totalTimeMs).sum();

        System.out.printf("%nVerification:%n");
        System.out.printf("Distance match: %.6f (original) vs %.6f (summaries)%n", totalDistance, summaryTotalDistance);
        System.out.printf("Time match: %s (original) vs %s (summaries)%n",
                formatDuration(totalTimeMs), formatDuration(summaryTotalTime));
    }

    // NEW METHOD: Format duration for display
    private static String formatDuration(long totalMs) {
        long totalSeconds = totalMs / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        long millis = totalMs % 1000;

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis);
    }

    // ... (all your existing helper methods remain the same)
    private static void copySummaryRows(Sheet sourceSheet, Sheet targetSheet, Workbook workbook, int startRow) {
        // ... existing implementation
    }

    private static void copyRow(Row source, Row target, Workbook workbook) {
        // ... existing implementation
    }

    private static void writeDataRecordToRow(DataRecord record, Row row, Workbook workbook) {
        // ... existing implementation
    }

    private static void createCell(Row row, int column, String value) {
        // ... existing implementation
    }

    private static void createCell(Row row, int column, double value) {
        // ... existing implementation
    }

    // Helper methods for cell value extraction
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
                    if (num == (long) num) {
                        return String.valueOf((long) num);
                    } else {
                        return String.valueOf(num);
                    }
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
                try {
                    return Double.parseDouble(cell.getStringCellValue().trim());
                } catch (NumberFormatException e) {
                    return 0;
                }
            case FORMULA:
                try {
                    return cell.getNumericCellValue();
                } catch (Exception e) {
                    return 0;
                }
            default:
                return 0;
        }
    }

    private static LocalDateTime parseTimestamp(String timestampStr) {
        if (timestampStr == null || timestampStr.trim().isEmpty()) {
            return null;
        }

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
    }

    static class TimeDistancePoint {
        LocalDateTime time;
        double distance;

        TimeDistancePoint(LocalDateTime time, double distance) {
            this.time = time;
            this.distance = distance;
        }
    }

    // NEW CLASS: For half-hour summaries
    static class HalfHourSummary {
        LocalDateTime intervalStart;
        LocalDateTime intervalEnd;
        double totalDistance;
        long totalTimeMs;
        int recordCount;
    }
}
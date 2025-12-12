package helper;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HalfHourOnCorrectedChunks {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

    public static void main(String[] args) {
        try {
            String Machine="6J1831";
            String inputFile = "test-output/TestCorrection/corrected_SN6J1831.xlsx";
//            String inputFile = "test-output/CorrectedChunks/corrected_harvester_logs_20251010_SN6H1650.xlsx";
//            String inputFile = "test-output/CorrectedChunks/corrected_SN6J1831_20251118_150341.xlsx";
            String outputFile = "test-output/TestCorrection/"+Machine+".xlsx";

            processExcelFile(inputFile, outputFile);
            System.out.println("Processing completed successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void processExcelFile(String inputPath, String outputPath) throws IOException {

        List<TimeRange> timeRanges = readExcelData(inputPath);

        // Create half-hour chunks
        List<TimeChunk> halfHourChunks = createHalfHourChunks(timeRanges);

        // Write results to Excel
        writeResultsToExcel(outputPath, halfHourChunks);
    }

    private static List<TimeRange> readExcelData(String filePath) throws IOException {
        List<TimeRange> timeRanges = new ArrayList<>();
        org.apache.poi.openxml4j.util.ZipSecureFile.setMinInflateRatio(0.0);
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // Get first sheet

            // Skip header row (row 0)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String startTimeStr = getCellStringValue(row.getCell(0));
                    String endTimeStr = getCellStringValue(row.getCell(1));
                    String duration = getCellStringValue(row.getCell(2));
                    long durationSeconds = (long) row.getCell(3).getNumericCellValue();
                    long lastValue = (long) row.getCell(4).getNumericCellValue();
                    long firstValue = (long) row.getCell(5).getNumericCellValue();
                    long difference = (long) row.getCell(6).getNumericCellValue();

                    // Parse timestamps
                    LocalDateTime startTime = parseTimestamp(startTimeStr);
                    LocalDateTime endTime = parseTimestamp(endTimeStr);

                    timeRanges.add(new TimeRange(startTime, endTime, duration, durationSeconds,
                            lastValue, firstValue, difference));

                } catch (Exception e) {
                    System.err.println("Error parsing row " + i + ": " + e.getMessage());
                }
            }
        }

        return timeRanges;
    }

    private static List<TimeChunk> createHalfHourChunks(List<TimeRange> timeRanges) {
        if (timeRanges.isEmpty()) return new ArrayList<>();

        // Find overall time range
        LocalDateTime minTime = timeRanges.stream()
                .map(tr -> tr.startTime)
                .min(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        LocalDateTime maxTime = timeRanges.stream()
                .map(tr -> tr.endTime)
                .max(LocalDateTime::compareTo)
                .orElse(LocalDateTime.now());

        // Round down to nearest half hour
        minTime = roundDownToHalfHour(minTime);
        maxTime = roundUpToHalfHour(maxTime);

        List<TimeChunk> chunks = new ArrayList<>();

        // Create half-hour chunks
        LocalDateTime currentChunkStart = minTime;
        while (currentChunkStart.isBefore(maxTime)) {
            LocalDateTime currentChunkEnd = currentChunkStart.plusMinutes(30);

            TimeChunk chunk = new TimeChunk(currentChunkStart, currentChunkEnd);

            // Find time ranges that overlap with this chunk
            for (TimeRange range : timeRanges) {
                if (rangesOverlap(range.startTime, range.endTime, currentChunkStart, currentChunkEnd)) {
                    chunk.addTimeRange(range);
                }
            }

            chunks.add(chunk);
            currentChunkStart = currentChunkEnd;
        }

        return chunks;
    }

    private static LocalDateTime roundDownToHalfHour(LocalDateTime datetime) {
        int minute = datetime.getMinute();
        int roundedMinute = (minute < 30) ? 0 : 30;
        return datetime.withMinute(roundedMinute).withSecond(0).withNano(0);
    }

    private static LocalDateTime roundUpToHalfHour(LocalDateTime datetime) {
        LocalDateTime rounded = roundDownToHalfHour(datetime);
        if (rounded.isBefore(datetime)) {
            rounded = rounded.plusMinutes(30);
        }
        return rounded;
    }

    private static boolean rangesOverlap(LocalDateTime start1, LocalDateTime end1,
                                         LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    private static void writeResultsToExcel(String filePath, List<TimeChunk> chunks) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Half Hour Chunks");

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "Chunk Start Time", "Chunk End Time",
                    "Number of Ranges", "Total Duration (s)",
                    "Total Difference", "Ranges Details"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Fill data
            int rowNum = 1;
            for (TimeChunk chunk : chunks) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(chunk.startTime.format(formatter));
                row.createCell(1).setCellValue(chunk.endTime.format(formatter));
                row.createCell(2).setCellValue(chunk.getRangeCount());
                row.createCell(3).setCellValue(chunk.getTotalDuration());
                row.createCell(4).setCellValue(chunk.getTotalDifference());
                row.createCell(5).setCellValue(chunk.getRangesDetails());
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }
        }
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().format(formatter);
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private static LocalDateTime parseTimestamp(String timestampStr) {
        // Handle timestamps with varying precision
        if (timestampStr.length() > 23) {
            timestampStr = timestampStr.substring(0, 23);
        } else if (timestampStr.length() < 23) {
            // Pad with zeros if needed
            timestampStr = String.format("%-23s", timestampStr).replace(' ', '0');
        }
        return LocalDateTime.parse(timestampStr, formatter);
    }

    // Data classes
    static class TimeRange {
        LocalDateTime startTime;
        LocalDateTime endTime;
        String duration;
        long durationSeconds;
        long lastValue;
        long firstValue;
        long difference;

        public TimeRange(LocalDateTime startTime, LocalDateTime endTime, String duration,
                         long durationSeconds, long lastValue, long firstValue, long difference) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.duration = duration;
            this.durationSeconds = durationSeconds;
            this.lastValue = lastValue;
            this.firstValue = firstValue;
            this.difference = difference;
        }
    }

    static class TimeChunk {
        LocalDateTime startTime;
        LocalDateTime endTime;
        List<TimeRange> ranges;

        public TimeChunk(LocalDateTime startTime, LocalDateTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.ranges = new ArrayList<>();
        }

        public void addTimeRange(TimeRange range) {
            ranges.add(range);
        }

        public int getRangeCount() {
            return ranges.size();
        }

        public long getTotalDuration() {
            return ranges.stream().mapToLong(r -> r.durationSeconds).sum();
        }

        public long getTotalDifference() {
            return ranges.stream().mapToLong(r -> r.difference).sum();
        }

        public String getRangesDetails() {
            StringBuilder sb = new StringBuilder();
            for (TimeRange range : ranges) {
                sb.append(range.startTime.format(formatter))
                        .append(" to ")
                        .append(range.endTime.format(formatter))
                        .append("; ");
            }
            return sb.toString();
        }
    }
}
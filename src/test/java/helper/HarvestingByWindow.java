//package helper;
//
//import org.influxdb.InfluxDB;
//import org.influxdb.InfluxDBFactory;
//import org.influxdb.dto.Query;
//import org.influxdb.dto.QueryResult;
//
//import java.time.*;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.stream.Collectors;
//
//public class HarvestingByWindow {
//
//
//    private static final String INFLUX_DB_URL = "http://172.31.10.15:8086";
//    private static final String INFLUX_DB_NAME = "RConnectStagingTiger6";
//    private static final String MEASUREMENT_DEPTH = "candata";
//    private static final String MEASUREMENT_DISTANCE = "counterdata";
//    private static final String FIELD_DEPTH = "depthguidanceon";
//    private static final String FIELD_DISTANCE = "totaldistancefieldmeter";
//    private static final String MACHINE_NAME = "SN6H1589";
//    private static final int WINDOW_MINUTES = 30;
//
//    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneOffset.UTC);
//    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_INSTANT;
//
//    private final InfluxDB influxDB;
//
//    public static class HarvestRecord {
//        public LocalDateTime time;
//        public boolean depthGuidanceOn;
//        public double distanceHarvesting;
//
//        public HarvestRecord() {}
//
//        public HarvestRecord(LocalDateTime time, boolean depthGuidanceOn, double distanceHarvesting) {
//            this.time = time;
//            this.depthGuidanceOn = depthGuidanceOn;
//            this.distanceHarvesting = distanceHarvesting;
//        }
//    }
//
//    public static class HarvestingSlidingWindowResult {
//        public Map<Instant, Duration> timeByWindow = new HashMap<>();
//        public Map<Instant, Double> distanceByWindow = new HashMap<>();
//    }
//
//    public HarvestingByWindow() {
//        this.influxDB = InfluxDBFactory.connect(INFLUX_DB_URL);
//        this.influxDB.setDatabase(INFLUX_DB_NAME);
//    }
//
//    public static void main() {
//        try {
//            HarvestingByWindow calculator = new HarvestingByWindow();
//
//            String fromDateString = "2025-07-23T22:00:00Z";
//            String toDateString = "2025-07-24T22:00:00Z";
//
//
//            List<HarvestRecord> depthRecords = calculator.getHarvestingTimeRecords(
//                    INFLUX_DB_NAME, MEASUREMENT_DEPTH, FIELD_DEPTH,
//                    MACHINE_NAME, fromDateString, toDateString
//            );
//
//
//            HarvestRecord previousDayLastPoint = calculator.getLastPointOfPreviousDay(
//                    INFLUX_DB_NAME, MEASUREMENT_DEPTH, FIELD_DEPTH,
//                    MACHINE_NAME, fromDateString
//            );
//
//            depthRecords.add(previousDayLastPoint);
//
//
////            HarvestingSlidingWindowResult result = calculator.getHarvestingByWindow(depthRecords);
//
//
//            Duration totalTime = Duration.ZERO;
//            double totalDistance = 0;
//
//            List<Instant> sortedWindows = new ArrayList<>(result.timeByWindow.keySet());
//            Collections.sort(sortedWindows);
//
//            for (Instant windowStart : sortedWindows) {
//                Duration time = result.timeByWindow.get(windowStart);
//                double distance = result.distanceByWindow.getOrDefault(windowStart, 0.0);
//
//                totalTime = totalTime.plus(time);
//                totalDistance += distance;
//
//                Instant windowEnd = windowStart.plus(Duration.ofMinutes(WINDOW_MINUTES));
//                System.out.printf("%s–%s  Time: %s  Distance: %.2f m%n",
//                        TIME_FORMAT.format(windowStart),
//                        TIME_FORMAT.format(windowEnd),
//                        formatDuration(time),
//                        distance);
//            }
//
//            System.out.printf("%nTotal harvesting time: %s%n", formatDuration(totalTime));
//            System.out.printf("Total harvesting distance: %.2f m%n", totalDistance);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    public static Map<LocalDateTime, Duration> getHarvestingByWindow(List<HarvestRecord> points) {
//        final int windowMinutes = 30;
//        Map<LocalDateTime, Duration> result = new HashMap<>();
//
//        if (points == null || points.isEmpty()) return result;
//
//        // Sort records by time
//        points.sort(Comparator.comparing(HarvestRecord::getTime));
//
//        LocalDateTime onStart = null;
//        double totalDistance = 0.0;
//
//        for (HarvestRecord p : points) {
//            if (p.isDepthGuidanceOn()) {
//                if (onStart == null)
//                    onStart = p.getTime();
//            } else {
//                if (onStart != null) {
//                    LocalDateTime offTime = p.getTime();
//                    addIntervalToBuckets(onStart, offTime, result, windowMinutes);
//                    totalDistance += calculateHarvestingDistance(onStart, offTime);
//                    onStart = null;
//                }
//            }
//        }
//
//        // Handle case where machine was still ON at the end
//        if (onStart != null) {
//            LocalDateTime lastTime = points.get(points.size() - 1).getTime();
//            LocalDateTime windowEnd = roundUpToNextHalfHour(lastTime);
//            addIntervalToBuckets(onStart, windowEnd, result, windowMinutes);
//            totalDistance += calculateHarvestingDistance(onStart, windowEnd);
//        }
//
//        System.out.println("Total harvesting distance: " + totalDistance + " m");
//        return result;
//    }
//
//    private static LocalDateTime roundUpToNextHalfHour(LocalDateTime time) {
//        int minute = time.getMinute();
//        int extraMinutes = (minute < 30) ? 30 - minute : 60 - minute;
//        return time.plusMinutes(extraMinutes).withSecond(0).withNano(0);
//    }
//    public static double calculateHarvestingDistance(LocalDateTime startTime, LocalDateTime endTime) {
//        try {
//            double totalDistanceHarvesting = 0.0;
//
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");
//
//            String start = startTime.format(formatter);
//            String end = endTime.format(formatter);
//
//            List<HarvestRecord> records =getHarvestingDistanceRecords(
//                    INFLUX_DB_NAME, MEASUREMENT_DISTANCE, FIELD_DISTANCE,
//                    MACHINE_NAME, formatInstant(start), formatInstant(end)
//            );
//
//            if (records != null && !records.isEmpty()) {
//                totalDistanceHarvesting = records.get(records.size() - 1).getDistanceHarvesting()
//                        - records.get(0).getDistanceHarvesting();
//            }
//
//            return totalDistanceHarvesting;
//        } catch (Exception ex) {
//            throw new RuntimeException("Error calculating harvesting distance", ex);
//        }
//    }
//    public static void addIntervalToBuckets(
//            LocalDateTime start,
//            LocalDateTime end,
//            Map<LocalDateTime, Duration> buckets,
//            int windowMinutes) {
//
//        LocalDateTime windowStart = roundDownToHalfHour(start);
//
//        while (start.isBefore(end)) {
//            LocalDateTime windowEnd = windowStart.plusMinutes(windowMinutes);
//            LocalDateTime sliceEnd = end.isBefore(windowEnd) ? end : windowEnd;
//
//            Duration slice = Duration.between(start, sliceEnd);
//
//            buckets.merge(windowStart, slice, Duration::plus);
//
//            // move to the remaining part of the interval
//            start = sliceEnd;
//            windowStart = windowEnd;
//        }
//    }
//
//    private static LocalDateTime roundDownToHalfHour(LocalDateTime time) {
//        int minute = time.getMinute();
//        int roundedMinute = (minute < 30) ? 0 : 30;
//        return time.withMinute(roundedMinute).withSecond(0).withNano(0);
//    }
//    private void addTimeAndDistanceToBuckets(Instant start, Instant end, HarvestingSlidingWindowResult result) {
//        try {
//            List<HarvestRecord> distanceRecords = getHarvestingDistanceRecords(
//                    INFLUX_DB_NAME, MEASUREMENT_DISTANCE, FIELD_DISTANCE,
//                    MACHINE_NAME, formatInstant(start), formatInstant(end)
//            );
//
//            double totalDistance = 0;
//            if (distanceRecords != null && distanceRecords.size() >= 2) {
//                totalDistance = distanceRecords.get(distanceRecords.size() - 1).distanceHarvesting -
//                        distanceRecords.get(0).distanceHarvesting;
//            }
//
//            Duration totalTime = Duration.between(start, end);
//            if (totalTime.getSeconds() == 0) return;
//
//            Instant windowStart = roundDownToHalfHour(start);
//            Instant current = start;
//
//            while (current.isBefore(end)) {
//                Instant windowEnd = windowStart.plus(Duration.ofMinutes(WINDOW_MINUTES));
//                Instant sliceEnd = end.isBefore(windowEnd) ? end : windowEnd;
//
//                Duration slice = Duration.between(current, sliceEnd);
//
//
//                result.timeByWindow.merge(windowStart, slice, Duration::plus);
//
//                double ratio = (double) slice.getSeconds() / totalTime.getSeconds();
//                double proportionalDistance = totalDistance * ratio;
//
//                result.distanceByWindow.merge(windowStart, proportionalDistance, Double::sum);
//
//                current = sliceEnd;
//                windowStart = windowEnd;
//            }
//
//        } catch (Exception ex) {
//            System.out.println("Error calculating harvesting time and distance: " + ex.getMessage());
//            throw new RuntimeException(ex);
//        }
//    }
//
//
//    public List<HarvestRecord> getHarvestingTimeRecords(String bucket, String measurement,
//                                                        String fieldName, String machineName, String fromDate, String toDate) {
//
//        String query = String.format("SELECT \"%s\" FROM \"%s\".autogen.\"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time < '%s'",
//                fieldName, bucket, measurement, machineName, fromDate, toDate);
//
//        return executeQuery(query, true);
//    }
//
//    public HarvestRecord getLastPointOfPreviousDay(String bucket, String measurement,
//                                                   String fieldName, String machineName, String fromDate) {
//
//        String query = String.format("SELECT LAST(\"%s\") FROM \"%s\".autogen.\"%s\" WHERE \"machine\" = '%s' AND time < '%s'",
//                fieldName, bucket, measurement, machineName, fromDate);
//
//        List<HarvestRecord> records = executeQuery(query, true);
//        return records.isEmpty() ? new HarvestRecord() : records.get(0);
//    }
//
//    public List<HarvestRecord> getHarvestingDistanceRecords(String bucket, String measurement,
//                                                            String fieldName, String machineName, String fromDate, String toDate) {
//
//        String query = String.format("SELECT \"%s\" FROM \"%s\".autogen.\"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time <= '%s'",
//                fieldName, bucket, measurement, machineName, fromDate, toDate);
//
//        return executeQuery(query, false);
//    }
//
//    private List<HarvestRecord> executeQuery(String query, boolean isDepth) {
//        List<HarvestRecord> records = new ArrayList<>();
//
//        try {
//            QueryResult result = influxDB.query(new Query(query, INFLUX_DB_NAME));
//
//            if (result.hasError()) {
//                throw new RuntimeException("InfluxDB query error: " + result.getError());
//            }
//
//            for (QueryResult.Result res : result.getResults()) {
//                if (res.getSeries() == null) continue;
//
//                for (QueryResult.Series series : res.getSeries()) {
//                    List<String> columns = series.getColumns();
//                    int timeIdx = columns.indexOf("time");
//                    int valueIdx = columns.size() > 1 ? 1 : -1; // Assuming value is second column
//
//                    for (List<Object> row : series.getValues()) {
//                        Instant time = Instant.parse((String) row.get(timeIdx));
//
//                        if (isDepth) {
//                            boolean value = Boolean.parseBoolean(row.get(valueIdx).toString());
//                            records.add(new HarvestRecord(time, value, 0));
//                        } else {
//                            double value = Double.parseDouble(row.get(valueIdx).toString());
//                            records.add(new HarvestRecord(time, false, value));
//                        }
//                    }
//                }
//            }
//
//        } catch (Exception e) {
//            System.out.println("Error executing query: " + e.getMessage());
//        }
//
//        return records;
//    }
//
//
//    private Instant roundDownToHalfHour(Instant instant) {
//        ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
//        int minute = zdt.getMinute();
//        int roundedMinutes = (minute / 30) * 30;
//        return zdt.withMinute(roundedMinutes).withSecond(0).withNano(0).toInstant();
//    }
//
//    private Instant roundUpToNextHalfHour(Instant instant) {
//        return roundDownToHalfHour(instant).plus(Duration.ofMinutes(30));
//    }
//
//    private String formatInstant(Instant instant) {
//        return ISO_FORMAT.format(instant);
//    }
//
//    private static String formatDuration(Duration duration) {
//        long totalSeconds = duration.getSeconds();
//        long hours = totalSeconds / 3600;
//        long minutes = (totalSeconds % 3600) / 60;
//        long seconds = totalSeconds % 60;
//        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
//    }
//}
//package helper;
//
//import java.time.Duration;
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.time.ZoneOffset;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.ExecutionException;
//
//public class HarvestingTimeCalculatorKPI {
//
//    public static class HarvestRecord {
//        private Instant time;
//        private boolean depthGuidanceOn;
//        private double distanceHarvesting;
//
//        public HarvestRecord() {}
//
//        public HarvestRecord(Instant time, boolean depthGuidanceOn, double distanceHarvesting) {
//            this.time = time;
//            this.depthGuidanceOn = depthGuidanceOn;
//            this.distanceHarvesting = distanceHarvesting;
//        }
//
//        public Instant getTime() { return time; }
//        public void setTime(Instant time) { this.time = time; }
//
//        public boolean isDepthGuidanceOn() { return depthGuidanceOn; }
//        public void setDepthGuidanceOn(boolean depthGuidanceOn) { this.depthGuidanceOn = depthGuidanceOn; }
//
//        public double getDistanceHarvesting() { return distanceHarvesting; }
//        public void setDistanceHarvesting(double distanceHarvesting) { this.distanceHarvesting = distanceHarvesting; }
//    }
//
//    public static class HarvestingSlidingWindowResult {
//        private Map<Instant, Duration> timeByWindow = new HashMap<>();
//        private Map<Instant, Double> distanceByWindow = new HashMap<>();
//
//        public Map<Instant, Duration> getTimeByWindow() { return timeByWindow; }
//        public void setTimeByWindow(Map<Instant, Duration> timeByWindow) { this.timeByWindow = timeByWindow; }
//
//        public Map<Instant, Double> getDistanceByWindow() { return distanceByWindow; }
//        public void setDistanceByWindow(Map<Instant, Double> distanceByWindow) { this.distanceByWindow = distanceByWindow; }
//    }
//
//    public static class InfluxDbClient {
//        private String host;
//        private String username;
//        private String password;
//
//        public InfluxDbClient(String host, String username, String password) {
//            this.host = host;
//            this.username = username;
//            this.password = password;
//        }
//
//        public CompletableFuture<List<List<Object>>> queryAsync(String query) {
//            // This would be implemented with actual InfluxDB Java client
//            // For now, return empty result
//            return CompletableFuture.completedFuture(new ArrayList<>());
//        }
//    }
//
//    public static String InfluxDbHost = "http://172.31.10.15:8086/";
//    public static String InfluxBucket = "RConnectStagingTiger6";
//    public static String InfluxMeasurement1 = "candata";
//    public static String InfluxMeasurement2 = "counterdata";
//    public static String fieldName1 = "depthguidanceon";
//    public static String fieldName2 = "totaldistancefieldmeter";
//    public static String machineName = "SN6H1589";
//    public static String fromDateString = "2025-07-23T22:00:00Z";
//    public static String toDateString = "2025-07-24T22:00:00Z";
//    public static InfluxDbClient influxDbClient;
//
//    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;
//
//    public static void main() {
//        try {
//            influxDbClient = initializeDBClient();
//            List<HarvestRecord> recordsFuture = getHarvestingTimeRecords(InfluxBucket, InfluxMeasurement1, fieldName1,
//                    machineName, fromDateString, toDateString);
////            CompletableFuture<List<HarvestRecord>> recordsFuture =
////                getHarvestingTimeRecords(InfluxBucket, InfluxMeasurement1, fieldName1,
////                                       machineName, fromDateString, toDateString);
//
//            CompletableFuture<HarvestRecord> previousDayFuture =
//                getLastPointOfPreviousDay(InfluxBucket, InfluxMeasurement1, fieldName1,
//                                        machineName, fromDateString);
//
//            // Wait for both async operations to complete
//            List<HarvestRecord> records = recordsFuture.get();
//            HarvestRecord previousDayLastPoint = previousDayFuture.get();
//
//            records.add(previousDayLastPoint);
//
//            // Sliding Window for Harvesting Time and Distance
//            CompletableFuture<HarvestingSlidingWindowResult> resultFuture =
//                getHarvestingByWindow(records);
//
//            HarvestingSlidingWindowResult result = resultFuture.get();
//
//            Duration totalTime = Duration.ZERO;
//            double totalDistance = 0;
//
//            List<Instant> sortedKeys = new ArrayList<>(result.getTimeByWindow().keySet());
//            Collections.sort(sortedKeys);
//
//            for (Instant windowStart : sortedKeys) {
//                Duration time = result.getTimeByWindow().get(windowStart);
//                Double distance = result.getDistanceByWindow().getOrDefault(windowStart, 0.0);
//
//                totalTime = totalTime.plus(time);
//                totalDistance += distance;
//
//                LocalDateTime startTime = LocalDateTime.ofInstant(windowStart, ZoneId.systemDefault());
//                LocalDateTime endTime = LocalDateTime.ofInstant(windowStart.plus(Duration.ofMinutes(30)), ZoneId.systemDefault());
//
//                System.out.println(String.format("%s–%s Time: %s Distance: %.2f m",
//                    startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
//                    endTime.format(DateTimeFormatter.ofPattern("HH:mm")),
//                    formatDuration(time),
//                    distance));
//            }
//
//            System.out.println("\nTotal harvesting time: " + formatDuration(totalTime));
//            System.out.println(String.format("Total harvesting distance: %.2f m", totalDistance));
//
//        } catch (InterruptedException | ExecutionException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private static String formatDuration(Duration duration) {
//        long hours = duration.toHours();
//        long minutes = duration.toMinutes() % 60;
//        long seconds = duration.getSeconds() % 60;
//        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
//    }
//
//    public static void calculateHarvestingTimeinHours(List<HarvestRecord> records) {
//        try {
//            // Sort records by time
//            records.sort(Comparator.comparing(HarvestRecord::getTime));
//
//            Duration totalHarvestingTime = Duration.ZERO;
//            Instant startTime = null;
//
//            for (HarvestRecord record : records) {
//                if (record.isDepthGuidanceOn()) {
//                    if (startTime == null) {
//                        startTime = record.getTime();
//                    }
//                } else {
//                    if (startTime != null) {
//                        Duration interval = Duration.between(startTime, record.getTime());
//                        totalHarvestingTime = totalHarvestingTime.plus(interval);
//                        System.out.println("Harvested from " + startTime + " to " + record.getTime() +
//                                         " = " + interval);
//                        startTime = null;
//                    }
//                }
//            }
//
//            // Handle case where it ends with true
//            if (startTime != null) {
//                Instant endTime = records.get(records.size() - 1).getTime();
//                Duration interval = Duration.between(startTime, endTime);
//                totalHarvestingTime = totalHarvestingTime.plus(interval);
//                System.out.println("Harvested from " + startTime + " to " + endTime + " = " + interval);
//            }
//
//            System.out.println("\nTotal harvesting time: " + formatDuration(totalHarvestingTime));
//
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
//
//    public static CompletableFuture<Void> calculateHarvestingTimeAndDistance(List<HarvestRecord> records) {
//        return CompletableFuture.runAsync(() -> {
//            try {
//                records.sort(Comparator.comparing(HarvestRecord::getTime));
//
//                Duration totalHarvestingTime = Duration.ZERO;
//                Instant startTime = null;
//                double totalDistanceHarvesting = 0;
//
//                for (HarvestRecord record : records) {
//                    if (record.isDepthGuidanceOn()) {
//                        if (startTime == null) {
//                            startTime = record.getTime();
//                        }
//                    } else {
//                        if (startTime != null) {
//                            Duration interval = Duration.between(startTime, record.getTime());
//                            totalHarvestingTime = totalHarvestingTime.plus(interval);
//
//                            double distanceForInterval = calculateHarvestingDistance(startTime, record.getTime()).join();
//                            totalDistanceHarvesting += distanceForInterval;
//
//                            startTime = null;
//                        }
//                    }
//                }
//
//                // Handle case where it ends with true
//                if (startTime != null) {
//                    Instant endTime = records.get(records.size() - 1).getTime();
//                    Duration interval = Duration.between(startTime, endTime);
//                    totalHarvestingTime = totalHarvestingTime.plus(interval);
//
//                    double distanceForInterval = calculateHarvestingDistance(startTime, endTime).join();
//                    totalDistanceHarvesting += distanceForInterval;
//
//                    System.out.println("Harvested from " + startTime + " to " + endTime +
//                                     " = " + interval + " and harvested distance = " + distanceForInterval);
//                }
//
//                System.out.println("\nTotal harvesting time: " + formatDuration(totalHarvestingTime));
//                System.out.println("\nTotal harvesting time: " + totalHarvestingTime.toHours() + " hours");
//                System.out.println("\nTotal harvesting distance: " + totalDistanceHarvesting + " meters");
//
//            } catch (Exception ex) {
//                ex.printStackTrace();
//            }
//        });
//    }
//
//    public static CompletableFuture<Double> calculateHarvestingDistance(Instant startTime, Instant endTime) {
//        return CompletableFuture.supplyAsync(() -> {
//            try {
//                double totalDistanceHarvesting = 0;
//
//                String startStr = ISO_FORMATTER.format(startTime);
//                String endStr = ISO_FORMATTER.format(endTime);
//
//                List<HarvestRecord> records = getHarvestingDistanceRecords(
//                    InfluxBucket, InfluxMeasurement2, fieldName2,
//                    machineName, startStr, endStr).join();
//
//                if (records != null && records.size() > 0) {
//                    totalDistanceHarvesting = records.get(records.size() - 1).getDistanceHarvesting() -
//                                            records.get(0).getDistanceHarvesting();
//                }
//
//                return totalDistanceHarvesting;
//
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                return 0.0;
//            }
//        });
//    }
//    public static List<HarvestRecord> getHarvestingTimeRecords(
//            String influxDbBucket, String measurementName, String fieldName,
//            String machineName, String fromDateString, String toDateString) {
//
//        List<HarvestRecord> tagList = new ArrayList<>();
//
//        // Build the query
//        String query = String.format("SELECT \"%s\" FROM %s.autogen.\"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time < '%s'",
//                fieldName, influxDbBucket, measurementName, machineName, fromDateString, toDateString);
//
//        // Check if client is initialized
//        if (influxDbClient == null) {
//            System.out.println("InfluxDB client is not initialized");
//            return tagList;
//        }
//
//        try {
//            // Execute query and get response
//            List<List<Object>> response = influxDbClient.queryAsync(query).get();
//
//            // Process response
//            if (response == null || response.isEmpty()) {
//                System.out.println("No data returned from query");
//                return tagList;
//            }
//
//            for (List<Object> item : response) {
//                if (item.size() < 2) {
//                    continue; // Skip invalid items
//                }
//
//                HarvestRecord record = new HarvestRecord();
//                record.setTime(Instant.parse(item.get(0).toString()));
//                record.setDepthGuidanceOn(Boolean.parseBoolean(item.get(1).toString()));
//                tagList.add(record);
//            }
//
//        } catch (Exception ex) {
//            System.out.println("Error executing query: " + ex.getMessage());
//            ex.printStackTrace();
//        }
//
//        return tagList;
//    }
////    public static CompletableFuture<List<HarvestRecord>> getHarvestingTimeRecords(
////        String influxDbBucket, String measurementName, String fieldName,
////        String machineName, String fromDateString, String toDateString) {
////
////        return CompletableFuture.supplyAsync(() -> {
////            try {
////                List<HarvestRecord> tagList = new ArrayList<>();
////                String query = String.format("SELECT \"%s\" FROM %s.autogen.\"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time < '%s'",
////                    fieldName, influxDbBucket, measurementName, machineName, fromDateString, toDateString);
////
////                if (influxDbClient != null) {
////                    List<List<Object>> response = influxDbClient.queryAsync(query).get();
////
////                    if (response != null && !response.isEmpty()) {
////                        for (List<Object> item : response) {
////                            if (item.size() >= 2) {
////                                HarvestRecord record = new HarvestRecord();
////                                record.setTime(Instant.parse(item.get(0).toString()));
////                                record.setDepthGuidanceOn(Boolean.parseBoolean(item.get(1).toString()));
////                                tagList.add(record);
////                            }
////                        }
////                    }
////                }
////
////                return tagList;
////
////            } catch (Exception ex) {
////                ex.printStackTrace();
////                return new ArrayList<>();
////            }
////        });
////    }
////
//    public static CompletableFuture<HarvestRecord> getLastPointOfPreviousDay(
//        String influxDbBucket, String measurementName, String fieldName,
//        String machineName, String fromDateString) {
//
//        return CompletableFuture.supplyAsync(() -> {
//            try {
//                HarvestRecord tag = new HarvestRecord();
//                String query = String.format("SELECT LAST(\"%s\") FROM %s.autogen.\"%s\" WHERE \"machine\" = '%s' AND time < '%s'",
//                    fieldName, influxDbBucket, measurementName, machineName, fromDateString);
//
//                if (influxDbClient != null) {
//                    List<List<Object>> response = influxDbClient.queryAsync(query).get();
//
//                    if (response != null && !response.isEmpty()) {
//                        for (List<Object> item : response) {
//                            if (item.size() >= 2) {
//                                tag.setTime(Instant.parse(item.get(0).toString()));
//                                tag.setDepthGuidanceOn(Boolean.parseBoolean(item.get(1).toString()));
//                                return tag;
//                            }
//                        }
//                    }
//                }
//
//                return tag;
//
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                return new HarvestRecord();
//            }
//        });
//    }
//
//    public static CompletableFuture<List<HarvestRecord>> getHarvestingDistanceRecords(
//        String influxDbBucket, String measurementName, String fieldName,
//        String machineName, String fromDateString, String toDateString) {
//
//        return CompletableFuture.supplyAsync(() -> {
//            try {
//                List<HarvestRecord> tagList = new ArrayList<>();
//                String query = String.format("SELECT \"%s\" FROM %s.autogen.\"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time <= '%s'",
//                    fieldName, influxDbBucket, measurementName, machineName, fromDateString, toDateString);
//
//                if (influxDbClient != null) {
//                    List<List<Object>> response = influxDbClient.queryAsync(query).get();
//
//                    if (response != null && !response.isEmpty()) {
//                        for (List<Object> item : response) {
//                            if (item.size() >= 2) {
//                                HarvestRecord record = new HarvestRecord();
//                                record.setTime(Instant.parse(item.get(0).toString()));
//                                record.setDistanceHarvesting(Double.parseDouble(item.get(1).toString()));
//                                tagList.add(record);
//                            }
//                        }
//                    }
//                }
//
//                return tagList;
//
//            } catch (Exception ex) {
//                ex.printStackTrace();
//                return new ArrayList<>();
//            }
//        });
//    }
//
//    public static InfluxDbClient initializeDBClient() {
//        return new InfluxDbClient(InfluxDbHost, "", "");
//    }
//
//    // Sliding window calculation methods
//    public static CompletableFuture<HarvestingSlidingWindowResult> getHarvestingByWindow(List<HarvestRecord> points) {
//        return CompletableFuture.supplyAsync(() -> {
//            try {
//                final int WindowMinutes = 30;
//                List<HarvestRecord> data = new ArrayList<>(points);
//                data.sort(Comparator.comparing(HarvestRecord::getTime));
//
//                Map<Instant, Duration> timeBuckets = new HashMap<>();
//                Map<Instant, Double> distanceBuckets = new HashMap<>();
//
//                Instant onStart = null;
//
//                for (HarvestRecord p : data) {
//                    if (p.isDepthGuidanceOn()) {
//                        if (onStart == null) {
//                            onStart = p.getTime();
//                        }
//                    } else {
//                        if (onStart != null) {
//                            addTimeAndDistanceToBuckets(onStart, p.getTime(), timeBuckets, distanceBuckets, WindowMinutes);
//                            onStart = null;
//                        }
//                    }
//                }
//
//                if (onStart != null) {
//                    Instant lastTime = data.get(data.size() - 1).getTime();
//                    Instant windowEnd = roundUpToNextHalfHour(lastTime);
//                    addTimeAndDistanceToBuckets(onStart, windowEnd, timeBuckets, distanceBuckets, WindowMinutes);
//                }
//
//                HarvestingSlidingWindowResult result = new HarvestingSlidingWindowResult();
//                result.setTimeByWindow(timeBuckets);
//                result.setDistanceByWindow(distanceBuckets);
//
//                return result;
//
//            } catch (Exception ex) {
//                System.out.println("Error calculating harvesting time: " + ex.getMessage());
//                ex.printStackTrace();
//                return new HarvestingSlidingWindowResult();
//            }
//        });
//    }
//
//    private static void addTimeAndDistanceToBuckets(
//        Instant start, Instant end,
//        Map<Instant, Duration> timeBuckets,
//        Map<Instant, Double> distanceBuckets,
//        int windowMinutes) {
//
//        try {
//            String startStr = ISO_FORMATTER.format(start);
//            String endStr = ISO_FORMATTER.format(end);
//
//            List<HarvestRecord> records = getHarvestingDistanceRecords(
//                InfluxBucket, InfluxMeasurement2, fieldName2,
//                machineName, startStr, endStr).get();
//
//            double totalDistance = 0;
//            if (records != null && records.size() >= 2) {
//                totalDistance = records.get(records.size() - 1).getDistanceHarvesting() -
//                              records.get(0).getDistanceHarvesting();
//            }
//
//            Duration totalTime = Duration.between(start, end);
//            if (totalTime.getSeconds() == 0) return;
//
//            Instant windowStart = roundDownToHalfHour(start);
//            Instant current = start;
//
//            while (current.isBefore(end)) {
//                Instant windowEnd = windowStart.plus(Duration.ofMinutes(windowMinutes));
//                Instant sliceEnd = end.isBefore(windowEnd) ? end : windowEnd;
//
//                Duration slice = Duration.between(current, sliceEnd);
//
//                // Time Bucket
//                timeBuckets.merge(windowStart, slice, Duration::plus);
//
//                // Proportional Distance Bucket
//                double ratio = (double) slice.getSeconds() / totalTime.getSeconds();
//                double proportionalDistance = totalDistance * ratio;
//
//                distanceBuckets.merge(windowStart, proportionalDistance, Double::sum);
//
//                current = sliceEnd;
//                windowStart = windowEnd;
//            }
//
//        } catch (Exception ex) {
//            System.out.println("Error calculating harvesting time and distance: " + ex.getMessage());
//            ex.printStackTrace();
//        }
//    }
//
//    private static Instant roundDownToHalfHour(Instant t) {
//        LocalDateTime ldt = LocalDateTime.ofInstant(t, ZoneOffset.UTC);
//        int minutes = ldt.getMinute();
//        int roundedMinutes = (minutes / 30) * 30;
//        return ldt.withMinute(roundedMinutes).withSecond(0).withNano(0).toInstant(ZoneOffset.UTC);
//    }
//
//    private static Instant roundUpToNextHalfHour(Instant t) {
//        return roundDownToHalfHour(t).plus(Duration.ofMinutes(30));
//    }
//}
package helper;

import model.InfluxConfig;

import java.io.File;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.stream.Collectors;

public class HarvestingTimeCalc {

    private final InfluxConnector influxConnector;
    private final String fromDate;
    private final String toDate;
    private final String machine;
    private final String measurement1 = "candata";
    private final String measurement2 = "counterdata";
    private final String field1 = "depthguidanceon";
    private final String field2;
    private final boolean enableLogging;
    private Logger logger = null;

    public HarvestingTimeCalc(InfluxConfig config, String startDate, String endDate, String machine, String field2, boolean enableLogging) {
        this.influxConnector = new InfluxConnector(config);
        this.fromDate = startDate;
        this.toDate = endDate;
        this.machine = machine;
        this.field2 = field2;
        this.enableLogging = enableLogging;

        if (enableLogging) setupLogger();
    }

    private void setupLogger() {
        try {
            logger = Logger.getLogger("HarvesterLogger_" + machine);
            if (logger.getHandlers().length == 0) {
                new File("src/test/resources/logs/harvesters").mkdirs();
                String fromFormatted = fromDate.replace("-", "_").replace("T", "_").replace(":", "_").replace("Z", "");
                String toFormatted = toDate.replace("-", "_").replace("T", "_").replace(":", "_").replace("Z", "");
                String fileName = String.format("src/test/resources/logs/harvesters/%s_%s_%s.log", machine, fromFormatted, toFormatted);

                FileHandler fileHandler = new FileHandler(fileName, true);
                fileHandler.setFormatter(new SimpleFormatter());
                logger.addHandler(fileHandler);
                logger.setUseParentHandlers(false);
            }
        } catch (IOException e) {
            System.err.println("Logger setup failed: " + e.getMessage());
        }
    }

    public List<HarvesterRecord> getHarvestingTimeRecords() {
        String query = String.format("SELECT \"%s\" FROM \"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time < '%s'", field1, measurement1, machine, fromDate, toDate);
        try {
            List<Map<String, Object>> points = influxConnector.runQuery(query);
            List<HarvesterRecord> records = new ArrayList<>();
            for (Map<String, Object> point : points) {
                Instant time = Instant.parse(point.get("time").toString());
                boolean depthGuidance = Boolean.parseBoolean(point.get(field1).toString());
                records.add(new HarvesterRecord(time, depthGuidance, 0.0));
            }
            return records;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<HarvesterRecord> getHarvesteringDistanceRecords(String startTime, String endTime) {
        String query = String.format("SELECT \"%s\" FROM \"%s\" WHERE \"machine\" = '%s' AND time >= '%s' AND time <= '%s'", field2, measurement2, machine, startTime, endTime);
        List<Map<String, Object>> points = influxConnector.runQuery(query);
        List<HarvesterRecord> records = new ArrayList<>();
        for (Map<String, Object> point : points) {
            try {
                Instant time = Instant.parse(point.get("time").toString());
                double value = Double.parseDouble(point.get(field2).toString());
                records.add(new HarvesterRecord(time, false, value));
            } catch (Exception ignored) {}
        }
        return records;
    }

    public Optional<HarvesterRecord> fetchLastPointBefore() {
        String query = String.format("SELECT LAST(\"%s\") FROM \"%s\" WHERE \"machine\" = '%s' AND time < '%s'", field1, measurement2, machine, fromDate);
        try {
            List<Map<String, Object>> points = influxConnector.runQuery(query);
            if (!points.isEmpty()) {
                Map<String, Object> point = points.get(0);
                return Optional.of(new HarvesterRecord(Instant.parse(point.get("time").toString()), Boolean.parseBoolean(point.get(field1).toString()), 0.0));
            }
            return Optional.empty();
        } catch (Exception e) {
            System.err.printf("Error fetching last point before %s: %s%n", fromDate, e.getMessage());
            return Optional.empty();
        }
    }

    public double calculatedHarvesteringDistance(String startTime, String endTime) {
        List<HarvesterRecord> records = getHarvesteringDistanceRecords(startTime, endTime);
        if (!records.isEmpty()) {
            return records.get(records.size() - 1).getDistanceHarvesting() - records.get(0).getDistanceHarvesting();
        }
        return 0.0;
    }
    public HarvestingDistanceResult calculateHarvesteringDistance(String startTime, String endTime) {
        List<HarvesterRecord> records = getHarvesteringDistanceRecords(startTime, endTime);

        if (records.isEmpty()) {
            return new HarvestingDistanceResult(0.0, 0.0, 0.0);
        }

        if (records.size() == 1) {
            double last = records.get(0).getDistanceHarvesting();
            return new HarvestingDistanceResult(0.0, 0.0, last);
        }

        // if more than one record
        double first = records.get(0).getDistanceHarvesting();
        double last = records.get(records.size() - 1).getDistanceHarvesting();
        double difference = last - first;

        return new HarvestingDistanceResult(difference, first, last);

//        List<HarvesterRecord> records = getHarvesteringDistanceRecords(startTime, endTime);
//
//        if (!records.isEmpty()) {
//            double first = records.get(0).getDistanceHarvesting();
//            double last = records.get(records.size() - 1).getDistanceHarvesting();
//            double difference = last - first;
//
//            return new HarvestingDistanceResult(difference, first, last);
//        }
//
//        return new HarvestingDistanceResult(0.0, 0.0, 0.0);
    }
    public HarvesterResult calculateHarvestingTimeAndDistance(List<HarvesterRecord> records, Double totalFieldDistance, Double harvestedArea) {
        records.sort(Comparator.comparing(HarvesterRecord::getTime));
        Duration totalTime = Duration.ZERO;
        double totalDistance = 0.0;
        Instant startTime = null;
        HarvesterRecord prevRecord = null;

        for (HarvesterRecord record : records) {
            if (record.isDepthGuidanceOn()) {
                if (startTime == null) {
                    startTime = record.getTime();
                }
            } else if (startTime != null) {
                Instant endTime = record.getTime();
                Duration duration = Duration.between(startTime, endTime);
                totalTime = totalTime.plus(duration);
                HarvestingDistanceResult results = calculateHarvesteringDistance(startTime.toString(), endTime.toString());
                totalDistance += results.getDifference();
//                double distance = calculatedHarvesteringDistance(startTime.toString(), endTime.toString());
//                totalDistance += distance;
                String startStr = formatInstant(startTime);
                String endStr = formatInstant(endTime);
                String durationStr = formatDuration(duration);
                long millis = duration.getSeconds() * 1000 + duration.getNano() / 1_000_000;
                String miliSeconds = String.valueOf(millis);
                String logMessage = String.format(
                        "Harvestered from %s to %s = %s, distance = %.2f",
                        startStr,
                        endStr,
                        durationStr,
                        results.getDifference()
                );
                if (enableLogging && logger != null) logger.info(logMessage);
                System.out.println(logMessage);
                ExcelLogger.logToExcel(startStr, endStr, durationStr,millis,results.getLastValue() ,results.getFirstValue() ,results.getDifference() );
                startTime = null;
            }
        }
        ExcelLogger.saveAndClose(machine);
        return new HarvesterResult(totalTime, totalDistance, harvestedArea, totalFieldDistance);
    }

    public Optional<Double> getHarvestedArea() {
        String query = String.format("SELECT (last(totalharvestedarea)-first(totalharvestedarea))*0.0001 FROM %s WHERE time >= '%s' AND time < '%s' AND machine='%s'", measurement2, fromDate, toDate, machine);
        try {
            List<Map<String, Object>> points = influxConnector.runQuery(query);
            if (points.isEmpty()) return Optional.empty();
            return Optional.ofNullable((Double) points.get(0).get("last_first"));
        } catch (Exception e) {
            System.err.printf("Error fetching harvested area: %s%n", e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<Double> getTotalDistanceField() {
        String query = String.format("SELECT (last(%s) - first(%s)) FROM %s WHERE time >= '%s' AND time < '%s' AND machine = '%s'", field2, field2, measurement2, fromDate, toDate, machine);
        try {
            List<Map<String, Object>> points = influxConnector.runQuery(query);
            if (points.isEmpty()) return Optional.empty();
            return Optional.ofNullable((Double) points.get(0).get("last_first"));
        } catch (Exception e) {
            System.err.printf("Error fetching total distance field: %s%n", e.getMessage());
            return Optional.empty();
        }
    }

    public double calculateHarvestingSpeedKMPerH(Duration harvestingTime, double distanceMeters) {
        return calculateHarvestingSpeedMPerS(harvestingTime, distanceMeters) * 3.6;
    }

    public double calculateHarvestingSpeedMPerS(Duration harvestingTime, double distanceMeters) {
        Objects.requireNonNull(harvestingTime, "Harvesting time cannot be null");
        if (harvestingTime.isZero() || harvestingTime.isNegative()) throw new IllegalArgumentException("Invalid time: " + harvestingTime);
        if (distanceMeters < 0) throw new IllegalArgumentException("Negative distance: " + distanceMeters);
        double totalSeconds = harvestingTime.getSeconds();
        return Math.round((distanceMeters / totalSeconds) * 100.0) / 100.0;
    }

    private String formatInstant(Instant instant) {
        return DateTimeFormatter.ISO_LOCAL_DATE_TIME.withZone(ZoneId.systemDefault()).format(instant);
    }

    //    private String formatDuration(Duration duration) {
//        return duration.toMinutes() + " minutes";
//    }
    private String formatDuration(Duration duration) {
        long minutes = duration.toMinutes();
        long seconds = duration.minusMinutes(minutes).getSeconds();
        int nanos   = duration.minusMinutes(minutes).minusSeconds(seconds).getNano();

        return String.format("%d minutes, %d seconds, %d nanoseconds", minutes, seconds, nanos);
    }

}

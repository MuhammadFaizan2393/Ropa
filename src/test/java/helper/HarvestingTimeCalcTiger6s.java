package helper;

import model.InfluxConfig;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.influxdb.client.InfluxDBClient;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import helper.InfluxConnector;
import helper.HarvesterRecord;
import model.InfluxConfig;
import org.influxdb.dto.QueryResult;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.stream.Collectors;


import com.influxdb.client.InfluxDBClientFactory;

public class HarvestingTimeCalcTiger6s {

     private final InfluxConnector influxConnector;
        private final String fromDate;
        private final String toDate;
        private final String machine;
        //        private final String bucket;
        private final String measurement1;
        private final String measurement2;
        private final String field1;
        private final String field2;
        private static final Logger logger = Logger.getLogger(HarvestingTimeCalcTiger6s.class.getName());


        public HarvestingTimeCalcTiger6s(InfluxConfig config, String startDate, String endDate, String machine) {
            this.influxConnector = new InfluxConnector(config);
            this.fromDate = startDate;
            this.toDate = endDate;
            this.machine = machine;
//            this.bucket = config.bucket;
            this.measurement1 = "candata";
            this.measurement2 = "counterdata";
            this.field1 = "depthguidanceon";
            this.field2 = "totaldistancefield";
        }
        public List<HarvesterRecord> getHarvestingTimeRecords() {
            String query = String.format(
                    "SELECT \"%s\" FROM \"%s\" " +
                            "WHERE \"machine\" = '%s' " +
                            "AND time >= '%s' AND time < '%s'",
                    field1,
                    measurement1,
                    machine,
                    fromDate,
                    toDate
            );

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
            String query = String.format(
                    "SELECT \"%s\" FROM \"%s\" " +
                            "WHERE \"machine\" = '%s' " +
                            "AND time >= '%s' AND time <= '%s'",
                    field2, measurement2, machine, startTime, endTime);

            List<Map<String, Object>> points = influxConnector.runQuery(query);

            List<HarvesterRecord> records = new ArrayList<>();

            for (Map<String, Object> point : points) {
                try {
                    Instant time = Instant.parse(point.get("time").toString());
                    double value = Double.parseDouble(point.get(field2).toString());
                    records.add(new HarvesterRecord(time, false, value));
                } catch (Exception e) {
                    // Skip any records that fail to parse
                    continue;
                }
            }

            return records;
        }

        public Optional<HarvesterRecord> fetchLastPointBefore() {
            String query = String.format(
                    "SELECT LAST(\"%s\") FROM \"%s\" " +
                            "WHERE \"machine\" = '%s' AND time < '%s'",
                    field1, measurement2, machine, fromDate);

            try {
                List<Map<String, Object>> points = influxConnector.runQuery(query);
                if (!points.isEmpty()) {
                    Map<String, Object> point = points.get(0);
                    return Optional.of(new HarvesterRecord(
                            Instant.parse(point.get("time").toString()),
                            Boolean.parseBoolean(point.get(field1).toString()),
                            0.0
                    ));
                }
                return Optional.empty();
            } catch (Exception e) {
                System.err.printf("Error fetching last point before %s: %s%n", fromDate, e.getMessage());
                return Optional.empty();
            }
        }

        public double calculateHarvesteringDistance(String startTime, String endTime) {
            List<HarvesterRecord> records = getHarvesteringDistanceRecords(startTime, endTime);
            if (!records.isEmpty()) {
                return records.get(records.size() - 1).getDistanceHarvesting() - records.get(0).getDistanceHarvesting();
            }
            return 0.0;
        }

        public HarvesterResult calculateHarvestingTimeAndDistance(List<HarvesterRecord> records,Double totalFieldDistance,Double harvestedArea) {
        records.sort((r1, r2) -> r1.getTime().compareTo(r2.getTime()));
        Duration totalTime = Duration.ZERO;
        double totalDistance = 0.0;
        Instant startTime = null;

        for (HarvesterRecord record : records) {
            if (record.isDepthGuidanceOn()) {
                if (startTime == null) {
                    startTime = record.getTime();
                }
            } else if (startTime != null) {
                Duration duration = Duration.between(startTime, record.getTime());
                totalTime = totalTime.plus(duration);
                double distance = calculateHarvesteringDistance(
                        startTime.toString(),
                        record.getTime().toString()
                );
                totalDistance += distance;
                try {
                    FileHandler fileHandler = new FileHandler("src/test/resources/logs/"+machine+fromDate+".log", true); // true = append mode
                    fileHandler.setFormatter(new SimpleFormatter());
                    logger.addHandler(fileHandler);
                    logger.setUseParentHandlers(false); // disables console logging
                } catch (IOException e) {
                    e.printStackTrace();
                }
                logger.info(String.format("Harvestered from %s to %s = %s, distance = %.2f",
                        formatInstant(startTime),
                        formatInstant(record.getTime()),
                        formatDuration(duration),
                        distance));
                System.out.printf("Harvestered from %s to %s = %s, distance = %.2f%n",
                        formatInstant(startTime),
                        formatInstant(record.getTime()),
                        formatDuration(duration),
                        distance);
                startTime = null;
            }
        }

        if (startTime != null) {
            Instant endTime = records.get(records.size() - 1).getTime();
            Duration duration = Duration.between(startTime, endTime);
            totalTime = totalTime.plus(duration);
            double distance = calculateHarvesteringDistance(
                    startTime.toString(),
                    endTime.toString()
            );
            totalDistance += distance;
            System.out.printf("Harvestered from %s to %s = %s, distance = %.2f%n",
                    formatInstant(startTime),
                    formatInstant(endTime),
                    formatDuration(duration),
                    distance);
        }

//        Duration time = Duration.parse(totalTime);
        return new HarvesterResult(totalTime, totalDistance, harvestedArea,totalFieldDistance);
    }

        public Optional<Double> getHarvestedArea() {
            String query = String.format(
                    "SELECT (last(totalharvestedarea)-first(totalharvestedarea))*0.0001 " +
                            "FROM %s WHERE time >= '%s' AND time < '%s' AND machine='%s'",
                    measurement2, fromDate, toDate, machine);

            try {
                List<Map<String, Object>> points = influxConnector.runQuery(query);
                if (points.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.ofNullable((Double) points.get(0).get("last_first"));
            } catch (Exception e) {
                System.err.printf("Error fetching Total Harvestered Area: %s%n", e.getMessage());
                return Optional.empty();
            }
        }


        public Optional<Double> getTotalDistanceField() {
//        String value = INFLUX_DB_NAME.equals("RConnectStagingTiger6") ?
//                "totaldistancefieldmeter" : "totaldistancefield";
            String query = String.format(
                    "SELECT (last(%s) - first(%s)) * 0.001 " +
                            "FROM %s WHERE time >= '%s' AND time < '%s' AND machine = '%s'",
                    field2, field2, measurement2, fromDate, toDate, machine);

            try {
                List<Map<String, Object>> points = influxConnector.runQuery(query);
                if (points.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.ofNullable((Double) points.get(0).get("last_first"));
            } catch (Exception e) {
                System.err.printf("Error fetching Total Distance Field: %s%n", e.getMessage());
                return Optional.empty();
            }
        }

        //    public SpeedResult calculateHarvestingSpeed(Duration HarvesteringTime, double distanceMeters) {
//        double totalSeconds = HarvesteringTime.getSeconds();
//        if (totalSeconds == 0) {
//            return new SpeedResult(0.0, 0.0);
//        }
//
//        double speedMPerS = distanceMeters / totalSeconds;
//        double speedKmPerH = speedMPerS * 3.6;
//
//        return new SpeedResult(
//                Math.round(speedMPerS * 100.0) / 100.0,
//                Math.round(speedKmPerH * 100.0) / 100.0
//        );
//    }
        public double calculateHarvestingSpeedKMPerH(Duration harvestingTime, double distanceMeters) {
            return calculateHarvestingSpeedMPerS(harvestingTime, distanceMeters) * 3.6;
        }
        public double calculateHarvestingSpeedMPerS(Duration harvestingTime, double distanceMeters) {
            Objects.requireNonNull(harvestingTime, "Harvesting time cannot be null");

            if (harvestingTime.isZero() || harvestingTime.isNegative()) {
                throw new IllegalArgumentException("Harvesting time must be positive : "+harvestingTime);
            }
            if (distanceMeters < 0) {
                throw new IllegalArgumentException("Distance cannot be negative : "+distanceMeters);
            }

            double totalSeconds = harvestingTime.getSeconds();
            double speedMPerS = distanceMeters / totalSeconds;
            return Math.round(speedMPerS * 100.0) / 100.0;
        }
        private String formatInstant(Instant instant) {
            return DateTimeFormatter.ISO_LOCAL_DATE_TIME
                    .withZone(ZoneId.systemDefault())
                    .format(instant);
        }

        private String formatDuration(Duration duration) {
            return duration.toMinutes() + " minutes";
        }

//    // Helper record classes
////    public record HarvesterResult(Duration totalTime, double totalDistance) {}
//    public record SpeedResult(double speedMPerS, double speedKmPerH) {}

    }


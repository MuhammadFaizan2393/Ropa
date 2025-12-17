package helper;

import model.InfluxConfig;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;


import model.InfluxConfig;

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
import helper.LoaderRecord;
import model.InfluxConfig;
import org.influxdb.dto.QueryResult;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


import com.influxdb.client.InfluxDBClientFactory;

public class LoadingTimeCalcMaus5 {

        private final InfluxConnector influxConnector;
        private final String fromDate;
        private final String toDate;
        private final String machine;
        //        private final String bucket;
        private final String measurement1;
        private final String measurement2;
        private final String field1;
        private final String field2;

        public LoadingTimeCalcMaus5(InfluxConfig config, String startDate, String endDate, String machine) {
            this.influxConnector = new InfluxConnector(config);
            this.fromDate = startDate;
            this.toDate = endDate;
            this.machine = machine;
//            this.bucket = config.bucket;
            this.measurement1 = "candata";
            this.measurement2 = "counterdata";
            this.field1 = "machinedriveon";
            this.field2 = "b071truckconvspeed";
        }
        public List<LoaderRecord> getLoadingTimeRecords() {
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

                List<LoaderRecord> records = new ArrayList<>();

                for (Map<String, Object> point : points) {
                    Instant time = Instant.parse(point.get("time").toString());
                    boolean machinedriveon = Boolean.parseBoolean(point.get(field1).toString());

                    records.add(new LoaderRecord(time, machinedriveon, 0.0));
                }

                return records;
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }


        public List<LoaderRecord> getLoadingDistanceRecords(String startTime, String endTime) {
            String query = String.format(
                    "SELECT \"%s\" FROM \"%s\" " +
                            "WHERE \"machine\" = '%s' " +
                            "AND time >= '%s' AND time <= '%s'",
                    field2, measurement2, machine, startTime, endTime);

            List<Map<String, Object>> points = influxConnector.runQuery(query);

            List<LoaderRecord> records = new ArrayList<>();

            for (Map<String, Object> point : points) {
                try {
                    Instant time = Instant.parse(point.get("time").toString());
                    double value = Double.parseDouble(point.get(field2).toString());
                    records.add(new LoaderRecord(time, false, value));
                } catch (Exception e) {
                    // Skip any records that fail to parse
                    continue;
                }
            }

            return records;
        }

        public Optional<LoaderRecord> fetchLastPointBefore() {
            String query = String.format(
                    "SELECT LAST(\"%s\") FROM \"%s\" " +
                            "WHERE \"machine\" = '%s' AND time < '%s'",
                    field1, measurement2, machine, fromDate);

            try {
                List<Map<String, Object>> points = influxConnector.runQuery(query);
                if (!points.isEmpty()) {
                    Map<String, Object> point = points.get(0);
                    return Optional.of(new LoaderRecord(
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

        public double calculateloadingDistance(String startTime, String endTime) {
            List<LoaderRecord> records = getLoadingDistanceRecords(startTime, endTime);
            if (!records.isEmpty()) {
                return records.get(records.size() - 1).getDistanceLoading() - records.get(0).getDistanceLoading();
            }
            return 0.0;
        }

        public HarvesterResult calculateloadingTimeAndDistance(List<HarvesterRecord> records,Double totalFieldDistance,Double harvestedArea) {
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
                    double distance = calculateloadingDistance(
                            startTime.toString(),
                            record.getTime().toString()
                    );
                    totalDistance += distance;
//                System.out.printf("Harvestered from %s to %s = %s, distance = %.2f%n",
//                        formatInstant(startTime),
//                        formatInstant(record.getTime()),
//                        formatDuration(duration),
//                        distance);
                    startTime = null;
                }
            }

            if (startTime != null) {
                Instant endTime = records.get(records.size() - 1).getTime();
                Duration duration = Duration.between(startTime, endTime);
                totalTime = totalTime.plus(duration);
                double distance = calculateloadingDistance(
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

        //    public SpeedResult calculateloadingSpeed(Duration loadingTime, double distanceMeters) {
//        double totalSeconds = loadingTime.getSeconds();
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
        public double calculateloadingSpeedKMPerH(Duration Time, double distanceMeters) {
            return calculateSpeedMPerS(Time, distanceMeters) * 3.6;
        }
        public double calculateSpeedMPerS(Duration Time, double distanceMeters) {
            Objects.requireNonNull(Time, "loading time cannot be null");

            if (Time.isZero() || Time.isNegative()) {
                throw new IllegalArgumentException("loading time must be positive : "+Time);
            }
            if (distanceMeters < 0) {
                throw new IllegalArgumentException("Distance cannot be negative : "+distanceMeters);
            }

            double totalSeconds = Time.getSeconds();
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
////    public record loaderResult(Duration totalTime, double totalDistance) {}
//    public record SpeedResult(double speedMPerS, double speedKmPerH) {}

    }


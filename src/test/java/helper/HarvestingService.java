package helper;

import Utils.InfluxConfigLoader;
import Utils.PropertiesOperations;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import model.InfluxConfig;
import org.influxdb.dto.QueryResult;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import helper.KPIExtractor;

import javax.xml.xpath.XPath;

public class HarvestingService {
    KPIExtractor kpiExtractor = new KPIExtractor();
    public void executeHarvestingCalculations(int offset, String date, String machine,String machineType, String outputFile) {
        String[] utcTimes = processMachineForDate(offset, date);
        String start = utcTimes[0];
        String end = utcTimes[1];
//        Map<String, String> queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-tiger6.properties");
        InfluxConfig config = InfluxConfigLoader.loadConfigForEnv(machineType, "src/test/resources/data/influx-env.properties");
//        InfluxConnector influxConnector =new InfluxConnector(config);

        if (machineType.equals("Tiger6S")) {
//            HarvestingTimeCalcTiger6s calc = new HarvestingTimeCalcTiger6s(config, start, end, machine);
            HarvestingTimeCalc calc = new HarvestingTimeCalc(config, start, end, machine, "totaldistancefield", true);
//            HarvestingTimeCalc calc = new HarvestingTimeCalc(config, start, end, machine);
            Optional<Double> totalDistanceFieldcomplete = calc.getTotalDistanceField();
            Optional<Double> totalDistanceField = totalDistanceFieldcomplete
                    .map(value -> new BigDecimal(value)
                            .setScale(2, RoundingMode.HALF_UP)
                            .doubleValue());
            List<HarvesterRecord> harvestingRecords = calc.getHarvestingTimeRecords();
            Optional<HarvesterRecord> lastRecord = calc.fetchLastPointBefore();

            List<HarvesterRecord> allRecords = new ArrayList<>();
            lastRecord.ifPresent(allRecords::add);
            allRecords.addAll(harvestingRecords);
            Optional<Double> harvestedArea = calc.getHarvestedArea();
            double totalDistField = totalDistanceField.get();
            double harvestArea = harvestedArea.get();
            HarvesterResult result = calc.calculateHarvestingTimeAndDistance(allRecords,totalDistField,harvestArea);

            Duration totalHarvestingTime=result.totalharvestingTime();
            Double totalharvestedDistance=result.totalharvestedDistance();
            Double emptyRunField=result.calculateEmptyRunField();
            double emptyRunFieldrounded = new BigDecimal(emptyRunField)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            Double speedResultMperS = calc.calculateHarvestingSpeedMPerS(totalHarvestingTime,totalharvestedDistance);
            Double speedResultKMPerH = calc.calculateHarvestingSpeedKMPerH(totalHarvestingTime, totalharvestedDistance);
            Double speedResultKMPerHRounded = new BigDecimal(speedResultKMPerH)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            long totalSeconds = totalHarvestingTime.getSeconds();
            long hours = totalSeconds / 3600;
            long minutes = (totalSeconds % 3600) / 60;

            String formattedDuration = String.format(Locale.US, "%02d:%02d", hours, minutes);
//            user_calculates_kpi_percentages(emptyRunField,totalHarvestingTime);
            append_data_to_JSON(outputFile,speedResultKMPerHRounded,formattedDuration,totalDistanceField,emptyRunFieldrounded);
        }
        else {
            HarvestingTimeCalc calc = new HarvestingTimeCalc(config, start, end, machine, "totaldistancefieldmeter", true);

//            HarvestingTimeCalc calc = new HarvestingTimeCalc(config, start, end, machine);
            Optional<Double> totalDistanceFieldcomplete = calc.getTotalDistanceField();
            Optional<Double> totalDistanceField = totalDistanceFieldcomplete
                    .map(value -> new BigDecimal(value)
                            .setScale(2, RoundingMode.HALF_UP)
                            .doubleValue());
            List<HarvesterRecord> harvestingRecords = calc.getHarvestingTimeRecords();
            Optional<HarvesterRecord> lastRecord = calc.fetchLastPointBefore();

            List<HarvesterRecord> allRecords = new ArrayList<>();
            lastRecord.ifPresent(allRecords::add);
            allRecords.addAll(harvestingRecords);
            Optional<Double> harvestedArea = calc.getHarvestedArea();
            double totalDistField = totalDistanceField.get();
            double harvestArea = harvestedArea.get();
            HarvesterResult result = calc.calculateHarvestingTimeAndDistance(allRecords,totalDistField,harvestArea);

            Duration totalHarvestingTime=result.totalharvestingTime();
            Double totalharvestedDistance=result.totalharvestedDistance();
            Double emptyRunField=result.calculateEmptyRunField();
            double emptyRunFieldrounded = new BigDecimal(emptyRunField)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();


            Double speedResultMperS = calc.calculateHarvestingSpeedMPerS(totalHarvestingTime,totalharvestedDistance);
            Double speedResultKMPerH = calc.calculateHarvestingSpeedKMPerH(totalHarvestingTime, totalharvestedDistance);

            long totalSeconds = totalHarvestingTime.getSeconds();
            long hours = totalSeconds / 3600;
            long minutes = (totalSeconds % 3600) / 60;

            String formattedDuration = String.format(Locale.US, "%02d:%02d", hours, minutes);

            append_data_to_JSON(outputFile,speedResultKMPerH,formattedDuration,totalDistanceField,emptyRunFieldrounded);

        }

    }

    public void user_calculates_kpi_percentages(String EngineOperatingHours,String HarvestingTime, String RoadDistance) {

        int totalEngineMinutes = convertToMinutes(EngineOperatingHours);
        int harvestingMinutes = convertToMinutes(HarvestingTime);
        double roadDistance = Double.parseDouble(RoadDistance);

        // Assume Road Time = 0 since only distance is given (unless you have time data)
        double roadTimeMinutes = 0;

        // Calculate percentages
        double harvestingPercentage = (harvestingMinutes * 100.0) / totalEngineMinutes;
        double roadPercentage = (roadTimeMinutes * 100.0) / totalEngineMinutes;
        double standStillPercentage = 100.0 - harvestingPercentage - roadPercentage;

        // Output
        System.out.printf("Harvesting Time: %.2f%%%n", harvestingPercentage);
        System.out.printf("Road Distance: %.2f%%%n", roadPercentage);
        System.out.printf("Stand Still Time: %.2f%%%n", standStillPercentage);
    }

    private int convertToMinutes(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return (hours * 60) + minutes;
    }


    public String[] processMachineForDate(int timezoneOffsetHours, String localDateStr) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(localDateStr, dateFormatter);

        ZoneOffset offset = ZoneOffset.ofHours(timezoneOffsetHours);
        ZonedDateTime localStart = LocalDateTime.of(localDate, LocalTime.MIN)
                .atZone(offset);
        ZonedDateTime localEnd = localStart.plusDays(1);

        String startUtc = localStart.withZoneSameInstant(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_INSTANT);
        String endUtc = localEnd.withZoneSameInstant(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_INSTANT);

        return new String[]{startUtc, endUtc};
    }

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void append_data_to_JSON(String filePath,Double speed,String harvesting_time,Optional<Double> total_distance_field,Double empty_run_field) {
//        String filePath = "test-output/DataFromStaging/SN6H158920250716.json";

        try {
            File jsonFile = new File(filePath);
            ArrayNode existingData = (ArrayNode) mapper.readTree(jsonFile);

            ArrayNode newData = mapper.createArrayNode();

            newData.add(createEntry("km/h", "Harvesting speed", String.valueOf(speed)));
            newData.add(createEntry("seconds", "Harvesting Time", harvesting_time));
            newData.add(createEntry("meters", "Total Distance Field", total_distance_field.map(String::valueOf).orElse("N/A")));
            newData.add(createEntry("meters", "Empty Run Field", String.valueOf(empty_run_field)));

            existingData.addAll(newData);

            mapper.writeValue(jsonFile, existingData);

            System.out.println("Successfully merged and saved the JSON file.");

        } catch (IOException e) {
            System.err.println("Error processing JSON file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static ObjectNode createEntry(String unit, String kpi, String value) {
        ObjectNode entry = mapper.createObjectNode();
        entry.put("unit", unit);
        entry.put("kpi", kpi);
        entry.put("value", value);
//        if (value instanceof String) {
//            entry.put("value", (String) value);
//        } else if (value instanceof Number) {
//            if (value instanceof Integer) {
//                entry.put("value", (Integer) value);
//            } else if (value instanceof Double) {
//                entry.put("value", (Double) value);
//            }
//        }

        return entry;
    }



    public void executeHarvestingCalculationsofHalfHour(int offset, String date, String machine, String outputFile) {
        String[] utcTimes = processMachineForDate(offset, date);
        String start = utcTimes[0];
        String end = utcTimes[1];
        InfluxConfig config = InfluxConfigLoader.loadConfigForEnv("tiger6", "src/test/resources/data/influx-env.properties");

//        Harvesting Time and Distance calculations based on the Half hour window

//        HarvestingTimeCalc calc = new HarvestingTimeCalc(config,start, end, machine);
//        Optional<Double> totalDistanceField = calc.getTotalDistanceField();
//        List<HarvesterRecord> harvestingRecords = calc.getHarvestingTimeRecords();
//        Optional<HarvesterRecord> lastRecord = calc.fetchLastPointBefore();
//
//        List<HarvesterRecord> allRecords = new ArrayList<>();
//        lastRecord.ifPresent(allRecords::add);
//        allRecords.addAll(harvestingRecords);
//
//        HarvesterResult result = calc.calculateHarvestingTimeAndDistance(allRecords);
//        Optional<Double> harvestedArea = calc.getHarvestedArea();
//
//        Double speedResultMperS = calc.calculateHarvestingSpeedMPerS(result.getTotalTime(), result.getTotalDistance());
//        Double speedResultKMPerH = calc.calculateHarvestingSpeedKMPerH(result.getTotalTime(), result.getTotalDistance());
//
//        Duration harvestingDuration = result.getTotalTime();
//        long totalSeconds = harvestingDuration.getSeconds();
//        long hours = totalSeconds / 3600;
//        long minutes = (totalSeconds % 3600) / 60;
//
//        String formattedDuration = String.format(Locale.US, "%02d:%02d", hours, minutes);

//        append_data_to_JSON(outputFile,speedResultKMPerH,formattedDuration,totalDistanceField,result.getEmptyRunField());

    }
}
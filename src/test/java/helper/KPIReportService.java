package helper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import Utils.InfluxConfigLoader;
import Utils.PropertiesOperations; // assuming you have this
import model.InfluxConfig;
import org.influxdb.dto.QueryResult;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert;
import pages.KpiComparator;


public class KPIReportService {

    public void execute(String MACHINE, String date, int offset, List<String> envs, String machineType, String filePath,String seasonStartDate,String seasonEndDate) {
        String[] utcTimes = processMachineForDate(offset, date);
        String start_time = utcTimes[0];
        String end_time = utcTimes[1];
        KPIExtractor kpiExtractor=new KPIExtractor();
        System.out.println("Machine: " + MACHINE);
        System.out.println("Time range: " + start_time + " → " + end_time);
        KpiComparator kpiComparator=new KpiComparator();
        kpiComparator.SetDateMachine(start_time,end_time,MACHINE);
        Map<String, String> queries = new HashMap<>();

//        if(String.valueOf(machineType).equals("tiger6S")){
//            queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-tiger6s.properties");
//        }else{
//            queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-tiger6.properties");
//        }
        if (String.valueOf(machineType).equals("tiger6S")) {
            queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-tiger6s.properties");
        } else if (String.valueOf(machineType).equals("maus6")) {
            queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-maus6.properties");
        } else {
            queries = PropertiesOperations.loadPropertiesAsMap("src/test/resources/data/kpi-queries-tiger6.properties");
        }
        InfluxConfig config = InfluxConfigLoader.loadConfigForEnv(machineType, "src/test/resources/data/influx-env.properties");

        JSONArray kpiArray = new JSONArray();

        for (String env : envs) {
            System.out.println("\n--- ENV: " + env + " ---");
            InfluxConnector influx = new InfluxConnector(config);

            for (String kpiName : queries.keySet()) {
                try {
                    String rawQuery = queries.get(kpiName);

                    String finalQuery = rawQuery
                            .replace("{field}", config.field)
                            .replace("{bucket}", config.bucket)
                            .replace("{measurement}", config.measurement)
                            .replace("{machine}", MACHINE);

                    // Special handling for seasonal KPIs
                    if (kpiName.toLowerCase().contains("season")) {
                        String seasondate = seasondateZone(start_time,seasonStartDate);
                        String seasonto = seasondateZone(start_time,seasonEndDate);
                        finalQuery = finalQuery
                                .replace("{start}", seasondate)
                                .replace("{end}", seasonto);  // Using NewStart for both start and end
                    } else {
                        // Default time replacement for other KPIs
                        finalQuery = finalQuery
                                .replace("{start}", start_time)
                                .replace("{end}", end_time);
                    }

                    QueryResult result = influx.executeQuery(finalQuery);
                    String value = parseQueryResult(result);

                    double numericValue = Double.parseDouble(value);
                    String kpiLower = kpiName.toLowerCase();

                    JSONObject kpi = new JSONObject();
                    kpi.put("kpi", kpiName);

                    if (kpiLower.contains("hours")) {
                        long totalSeconds = (long) (numericValue * 3600);
                        long hours = totalSeconds / 3600;
                        long minutes = (totalSeconds % 3600) / 60;

                        String formattedDuration = String.format(Locale.US, "%02d:%02d", hours, minutes);
                        kpi.put("value", formattedDuration);
                        kpi.put("unit", "hh:mm");
                    } else {
                        kpi.put("value", String.format(Locale.US, "%.2f", numericValue));
                        kpi.put("unit", ""); // You can set appropriate units here
                    }

                    kpiArray.put(kpi);
                } catch (Exception e) {
                    System.err.println("Failed to query or parse KPI [" + kpiName + "]: " + e.getMessage());
                }
            }

            influx.close();
        }

        Assert.assertTrue(kpiExtractor.writeJsonToFile(filePath, kpiArray));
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

    private void processMachineData(String machine, String startUtc, String endUtc) {
        // Implementation of processMachineData
        System.out.printf("Processing machine %s from %s to %s%n", machine, startUtc, endUtc);
    }


    private String parseQueryResult(QueryResult result) {
        try {
            QueryResult.Series series = result.getResults().get(0).getSeries().get(0);
            Object value = series.getValues().get(0).get(1);
            return value.toString();
        } catch (Exception e) {
            return "N/A";
        }
    }
    public String seasondateZone(String dateWithTimezone,String snDat) {
      String input = dateWithTimezone;
        String output = "T" + input.split("T")[1];
        String result = snDat+output;
        return result;
    }
}

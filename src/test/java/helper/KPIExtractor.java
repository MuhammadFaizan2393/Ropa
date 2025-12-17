package helper;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Page;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class KPIExtractor {

    public void extractKPIToJson(Page page, String filePath) throws InterruptedException {

        String kpi_day_Xpath = "//div[@class='machinedata-holder ng-star-inserted']//ul//li";
        String kpi_season_lifetime_Xpath = "//div[@class='machinedata-holder']//ul//li";

        page.waitForSelector(kpi_day_Xpath);
        List<ElementHandle> kpi_day = page.locator(kpi_day_Xpath).elementHandles();
        Thread.sleep(1000);
        page.waitForSelector(kpi_season_lifetime_Xpath);
        List<ElementHandle> kpi_season_lifetime = page.locator(kpi_season_lifetime_Xpath).elementHandles();
        Thread.sleep(1000);

        JSONArray kpiArray = new JSONArray();
        try {
            for (int i = 0; i < kpi_day.size(); i++) {
                try {
                    String name = kpi_day.get(i).innerText().trim();
//                    System.out.println("Raw KPI text [" + i + "]: " + name);
                    KPIData KPIData = getdata(name);

                    JSONObject kpi = new JSONObject();
                    if(Objects.equals(KPIData.getKpiName(), "Total consumption")){
                        kpi.put("kpi", "total_fuel_consumption");
                    }
//                    else if(Objects.equals(KPIData.getKpiName(), "Total consumption")){
//                        kpi.put("kpi", "total_distance_field"+KPIData.getKpiName());
//                    }
                    else{
                        kpi.put("kpi", KPIData.getKpiName());
                    }
                    kpi.put("value", KPIData.getKpiValue());
//                    kpi.put("unit", KPIData.getKpiUnit());

                    kpiArray.put(kpi);
//                    System.out.println("Final KPI Array: " + kpiArray.toString(2));

                } catch (Exception e) {
                    // Optional: log or skip silently
                    System.err.println("Failed to parse KPI from kpi_day index " + i + ": " + e.getMessage());
                }
            }

            for (int i = 0; i < kpi_season_lifetime.size(); i++) {
                try {
                    String name = kpi_season_lifetime.get(i).innerText().trim();
                    KPIData KPIData = getdata(name);

                    JSONObject kpi = new JSONObject();

                    if (i < 2) {
                        kpi.put("kpi", "Lifetime " + KPIData.getKpiName());
                        kpi.put("value", KPIData.getKpiValue()); // No prefix for value
                    }
                    // Next two iterations (Season)
                    else if (i < 4) {
                        kpi.put("kpi", "Seasonal " + KPIData.getKpiName());
                        kpi.put("value", KPIData.getKpiValue()); // No prefix for value
                    }
                    // Fallback (if more than 4)
                    else {
                        kpi.put("kpi", KPIData.getKpiName());
                        kpi.put("value", KPIData.getKpiValue());
                    }
                    kpiArray.put(kpi);
//                    System.out.println("Final KPI Array: " + kpiArray.toString(2));

                } catch (Exception e) {
                    // Optional: log or skip silently
                    System.err.println("Failed to parse KPI from kpi_season_lifetime index " + i + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // This would catch non-loop-related errors
        }

//        System.out.println("Final KPI Array: " + kpiArray.toString(2));

        Assert.assertTrue(writeJsonToFile(filePath,kpiArray));
        // Save JSON to file
//        try (FileWriter file = new FileWriter(filePath)) {
//            file.write(kpiArray.toString(2)); // pretty print
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
    }

    public KPIData getdata(String input) {
//        String input = "Harvested area\n2,391.1 ha";

        // Split by newline
        String[] parts = input.split("\n");
        String kpiName = parts[0];

        // Extract value and unit
        String[] valueAndUnit = parts[1].split(" ");
        String kpiValue = valueAndUnit[0].replace(",", ""); // remove comma if needed
        String kpiUnit = valueAndUnit[1];

//        System.out.println("KPI_Name: " + kpiName);
//        System.out.println("KPI_Value: " + kpiValue);
//        System.out.println("KPI_Unit: " + kpiUnit);

        return new KPIData(kpiName, kpiValue, kpiUnit);
    }

    public boolean writeJsonToFile(String filePath, org.json.JSONArray kpiArray) {
        try {
            File file = new File(filePath);

            // Create parent directories if they don't exist
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            // Create file if it doesn't exist
            if (!file.exists()) {
                file.createNewFile();
            }

            // Overwrite file content
            try (FileWriter writer = new FileWriter(file, false)) {
                writer.write(kpiArray.toString(2)); // pretty print with indent=2
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return true;
    }
    public Map<String, String> loadKpiJson(String filePath) {
        Map<String, String> map = new HashMap<>();
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JSONArray arr = new JSONArray(content);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String kpi = obj.getString("kpi").trim();
                String value = obj.getString("value").trim();
                map.put(kpi, value);
            }
        } catch (IOException | JSONException e) {
            throw new RuntimeException("Error reading or parsing file: " + filePath, e);
        }
        return map;
    }

    private boolean isEqual(String val1, String val2) {
        try {
            double d1 = Double.parseDouble(val1);
            double d2 = Double.parseDouble(val2);
            return Math.abs(d1 - d2) < 0.01;  // allow small rounding error
        } catch (NumberFormatException e) {
            return val1.equals(val2); // fallback to string equality
        }
    }
    public String normalizeKey(String key) {
        return key
                .toLowerCase()                // case-insensitive
                .replaceAll("[^a-z0-9]", "") // remove all non-alphanumeric
                .trim();
    }


}
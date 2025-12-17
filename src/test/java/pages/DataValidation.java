package pages;

import Utils.InfluxDBUtil;
import org.influxdb.dto.QueryResult;

public class DataValidation {
    public void queryTotalFuelConsumption(String value1,String machine) {
        String query = String.format("SELECT '%s' FROM candata WHERE machine = '%s' LIMIT 100", value1,machine);

        QueryResult result = InfluxDBUtil.executeQuery(query);

        if (!result.hasError() && !result.getResults().isEmpty()) {
            result.getResults().get(0).getSeries().forEach(series -> {
                series.getValues().forEach(value -> {
                    System.out.println("Total Fuel Consumption: " + value);
                });
            });
        } else {
            System.out.println("No data found or error in query execution.");
        }
    }
}

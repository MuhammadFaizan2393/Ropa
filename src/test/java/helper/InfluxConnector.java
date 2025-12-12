package helper;

import model.InfluxConfig;
import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfluxConnector {
    private final String host;
    private final String username;
    private final String password;
    private final String bucket;

    private final InfluxDB influxDB;  // ✅ Declare InfluxDB instance

    public InfluxConnector(InfluxConfig config) {
        this.host = config.host;
        this.username = config.username;
        this.password = config.password;
        this.bucket = config.bucket;
        String influxUrl = "http://" + host;
        this.influxDB = InfluxDBFactory.connect(influxUrl, username, password); // ✅ Initialize it
    }

    public List<Map<String, Object>> runQuery(String queryString) {
        List<Map<String, Object>> results = new ArrayList<>();
        try {
            Query query = new Query(queryString, bucket);
            QueryResult result = influxDB.query(query);

            if (result.hasError()) {
                throw new RuntimeException("InfluxDB query error: " + result.getError());
            }

            List<QueryResult.Result> resultList = result.getResults();
            if (resultList == null || resultList.isEmpty()) {
                return results;
            }

            for (QueryResult.Result res : resultList) {
                if (res.getSeries() == null) continue;

                for (QueryResult.Series series : res.getSeries()) {
                    List<String> columns = series.getColumns();
                    for (List<Object> valueRow : series.getValues()) {
                        Map<String, Object> point = new HashMap<>();
                        for (int i = 0; i < columns.size(); i++) {
                            point.put(columns.get(i), valueRow.get(i));
                        }
                        results.add(point);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to run InfluxDB query: " + e.getMessage(), e);
        }

        return results;
    }

    public void close() {
        influxDB.close();
    }
    public QueryResult executeQuery(String queryString) {
        Query query = new Query(queryString, bucket);
        return influxDB.query(query);
    }
}

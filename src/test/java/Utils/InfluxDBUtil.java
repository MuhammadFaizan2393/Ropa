package Utils;

import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;

public class InfluxDBUtil {
    private static final String URL = "172.31.20.23:8086"; // Replace with your InfluxDB URL
    private static final String USERNAME = "your_username";    // User Name
    private static final String PASSWORD = "your_password";    //  password
    private static final String DATABASE = "tiger6s.ApplicationLayerTiger6S"; // Replace with your database

    private static InfluxDB influxDB;

    // Initialize InfluxDB connection
    static {
        influxDB = InfluxDBFactory.connect(URL, USERNAME, PASSWORD);
        influxDB.setDatabase(DATABASE);
    }

    public static QueryResult executeQuery(String query) {
        return influxDB.query(new Query(query, DATABASE));
    }

    public static void closeConnection() {
        influxDB.close();
    }
}

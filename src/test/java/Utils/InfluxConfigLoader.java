package Utils;

import model.InfluxConfig;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class InfluxConfigLoader {

    public static InfluxConfig loadConfigForEnv(String envName, String filePath) {
        Properties props = new Properties();
        try (FileInputStream input = new FileInputStream(filePath)) {
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load InfluxDB properties", e);
        }

        String prefix = envName.toLowerCase();
        String host = props.getProperty(prefix + ".INFLUX_DB_HOST");
        String port = props.getProperty(prefix + ".INFLUX_DB_PORT");
        String username = props.getProperty(prefix + ".INFLUX_DB_USER");
        String password = props.getProperty(prefix + ".INFLUX_DB_PASSWORD");
        String bucket = props.getProperty(prefix + ".INFLUX_DB_BUCKET");
        String measurement = props.getProperty(prefix + ".INFLUX_MEASUREMENT1");
        String field = props.getProperty(prefix + ".FIELD1");

        if (host == null || username == null || password == null || bucket == null) {
            throw new IllegalArgumentException("Missing configuration for environment: " + envName);
        }

        return new InfluxConfig(host, username, password, bucket,measurement,field);
    }
}

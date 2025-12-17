package model;

public class InfluxConfig {
    public String host;
    public String username;
    public String password;
    public String bucket;
    public String measurement;
    public String field;
    public InfluxConfig(String host, String username, String password, String bucket,String measurement,String field) {
        this.host = host;
        this.username = username;
        this.password = password;
        this.bucket = bucket;
        this.measurement=measurement;
        this.field=field;
    }
}

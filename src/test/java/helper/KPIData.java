package helper;


public class KPIData {
    private String kpiName;
    private String kpiValue;
    private String kpiUnit;

    public KPIData(String kpiName, String kpiValue, String kpiUnit) {
        this.kpiName = kpiName;
        this.kpiValue = kpiValue;
        this.kpiUnit = kpiUnit;
    }

    public String getKpiName() {
        return kpiName;
    }

    public String getKpiValue() {
        return kpiValue;
    }

    public String getKpiUnit() {
        return kpiUnit;
    }

    @Override
    public String toString() {
        return "KPIData{" +
                "kpiName='" + kpiName + '\'' +
                ", kpiValue='" + kpiValue + '\'' +
                ", kpiUnit='" + kpiUnit + '\'' +
                '}';
    }
}

package helper;
import java.time.Duration;


public class HarvesterResult {
    private final Duration totalharvestingTime;
    private final double totalharvestedDistance;
    private final double harvestedArea;
    private final double totalDistanceField;
    private final double emptyRunField;

    public HarvesterResult(Duration totalTime, double totalDistance,
                         double harvestedArea, double totalDistanceField) {
        this.totalharvestingTime = totalTime;
        this.totalharvestedDistance = totalDistance;
        this.harvestedArea = harvestedArea;
        this.totalDistanceField = totalDistanceField;
        this.emptyRunField = calculateEmptyRunField();
    }

    public double calculateEmptyRunField() {
        if (harvestedArea <= 0) {
            return 0.0;
        }
        return (totalDistanceField - totalharvestedDistance) / harvestedArea;
    }

    public Duration totalharvestingTime() {
        return totalharvestingTime;
    }

    public double totalharvestedDistance() {
        return totalharvestedDistance;
    }

    public double getHarvestedArea() {
        return harvestedArea;
    }

    public double getTotalDistanceField() {
        return totalDistanceField;
    }

    @Override
    public String toString() {
        return String.format(
                "HarvestResult[time=%s, distance=%.2fm, area=%.2fha, totalDistance=%.2fm, emptyRun=%.2fm/ha]",
                totalharvestingTime,
                totalharvestedDistance,
                harvestedArea,
                totalDistanceField,
                emptyRunField
        );
    }

}
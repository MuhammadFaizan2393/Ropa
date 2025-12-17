package helper;

public class HarvestingDistanceResult {
    private final double difference;
    private final double firstValue;
    private final double lastValue;

    public HarvestingDistanceResult(double difference, double firstValue, double lastValue) {
        this.difference = difference;
        this.firstValue = firstValue;
        this.lastValue = lastValue;
    }

    public double getDifference() {
        return difference;
    }

    public double getFirstValue() {
        return firstValue;
    }

    public double getLastValue() {
        return lastValue;
    }

    @Override
    public String toString() {
        return String.format("Difference=%.4f, First=%.4f, Last=%.4f",
                difference, firstValue, lastValue);
    }
}

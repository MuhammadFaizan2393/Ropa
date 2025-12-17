package helper;

import java.time.Duration;

public class HarvestWindowData {
    private Duration duration;
    private double seconds;
    private double distance;

    public HarvestWindowData(Duration duration, double seconds, double distance) {
        this.duration = duration;
        this.seconds = seconds;
        this.distance = distance;
    }

    public Duration getDuration() { return duration; }
    public void setDuration(Duration duration) { this.duration = duration; }

    public double getSeconds() { return seconds; }
    public void setSeconds(double seconds) { this.seconds = seconds; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    @Override
    public String toString() {
        return String.format("HarvestWindowData[duration=%s, seconds=%.2f, distance=%.2f]",
                duration, seconds, distance);
    }
}
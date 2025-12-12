package helper;

import java.time.LocalDateTime;

public class HarvestRecord {
    private LocalDateTime time;
    private boolean depthGuidanceOn;
    private double distanceHarvesting;

    public HarvestRecord() {}

    public HarvestRecord(LocalDateTime time, boolean depthGuidanceOn, double distanceHarvesting) {
        this.time = time;
        this.depthGuidanceOn = depthGuidanceOn;
        this.distanceHarvesting = distanceHarvesting;
    }

    // Getters and setters
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }

    public boolean isDepthGuidanceOn() { return depthGuidanceOn; }
    public void setDepthGuidanceOn(boolean depthGuidanceOn) { this.depthGuidanceOn = depthGuidanceOn; }

    public double getDistanceHarvesting() { return distanceHarvesting; }
    public void setDistanceHarvesting(double distanceHarvesting) { this.distanceHarvesting = distanceHarvesting; }
}
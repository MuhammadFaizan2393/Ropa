package helper;

import java.time.Instant;

public class HarvesterRecord {
    private final Instant time;
    private final boolean depthGuidanceOn;
    private final double distanceHarvesting;

    public HarvesterRecord(Instant time, boolean depthGuidanceOn, double distanceHarvesting) {
        this.time = time;
        this.depthGuidanceOn = depthGuidanceOn;
        this.distanceHarvesting = distanceHarvesting;
    }

    // Getters
    public Instant getTime() {
        return time;
    }

    public boolean isDepthGuidanceOn() {
        return depthGuidanceOn;
    }

    public double getDistanceHarvesting() {
        return distanceHarvesting;
    }
}
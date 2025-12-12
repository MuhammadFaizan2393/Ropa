package helper;

import java.time.Duration;
import java.time.Instant;

public class DistanceAnalyzer {

    public static class TimeDistance {
        public Instant time;
        public double distance;

        public TimeDistance(Instant time, double distance) {
            this.time = time;
            this.distance = distance;
        }
    }

    public static class Chunk {
        public TimeDistance start;
        public TimeDistance end;
        public long durationSeconds;
        public double durationMillis; // Added milliseconds duration
        public double distanceCovered;

        public Chunk(TimeDistance start, TimeDistance end) {
            this.start = start;
            this.end = end;

            Duration duration = Duration.between(start.time, end.time);
            this.durationSeconds = duration.getSeconds();
            this.durationMillis = duration.toMillis(); // Get duration in milliseconds
            this.distanceCovered = end.distance - start.distance;
        }

        @Override
        public String toString() {
            return String.format("Chunk: %s to %s | Duration: %ds (%.0fms) | Distance: %.2f",
                    start.time, end.time, durationSeconds, durationMillis, distanceCovered);
        }
    }

    public static TimeDistance calculatePoint(TimeDistance start, TimeDistance end, Instant targetTime) {
        // Calculate using milliseconds for better precision
        long totalMillis = Duration.between(start.time, end.time).toMillis();
        double totalDistanceDiff = end.distance - start.distance;
        double ratePerMilli = totalDistanceDiff / totalMillis;

        long millisToTarget = Duration.between(start.time, targetTime).toMillis();
        double targetDistance = start.distance + (millisToTarget * ratePerMilli);

        return new TimeDistance(targetTime, targetDistance);
    }

    public static Chunk[] calculateChunksWithMissedPoint(TimeDistance point1, TimeDistance point2, Instant missedTime) {
        TimeDistance missedPoint = calculatePoint(point1, point2, missedTime);

        Chunk chunk1 = new Chunk(point1, missedPoint);
        Chunk chunk2 = new Chunk(missedPoint, point2);

        return new Chunk[]{chunk1, chunk2};
    }

    public static void main(String[] args) {
        TimeDistance point1 = new TimeDistance(Instant.parse("2025-09-12T09:34:47.617Z"), 11939603);
        TimeDistance point2 = new TimeDistance(Instant.parse("2025-09-12T09:35:40.009Z"), 11939658);
        Instant missedTime = Instant.parse("2025-09-12T09:35:15.493Z");

        Chunk[] chunks = calculateChunksWithMissedPoint(point1, point2, missedTime);

        System.out.println("=== Missed Point Analysis ===");
        System.out.printf("Known Point 1: %s - Distance: %.2f%n", point1.time, point1.distance);
        System.out.printf("Known Point 2: %s - Distance: %.2f%n", point2.time, point2.distance);
        System.out.printf("Missed Point Time: %s%n%n", missedTime);

        System.out.println("=== Calculated Chunks ===");
        for (int i = 0; i < chunks.length; i++) {
            Chunk chunk = chunks[i];
            System.out.printf("Chunk %d:%n", i + 1);
            System.out.printf("  Start: %s (%.2f)%n", chunk.start.time, chunk.start.distance);
            System.out.printf("  End:   %s (%.2f)%n", chunk.end.time, chunk.end.distance);
            System.out.printf("  Duration: %d seconds (%.0f milliseconds)%n",
                    chunk.durationSeconds, chunk.durationMillis);
            System.out.printf("  Distance covered: %.2f%n%n", chunk.distanceCovered);
        }

        // Verify with milliseconds precision
        double totalCalculatedDistance = chunks[0].distanceCovered + chunks[1].distanceCovered;
        double actualTotalDistance = point2.distance - point1.distance;
        System.out.printf("Verification:%n");
        System.out.printf("Total calculated distance: %.8f%n", totalCalculatedDistance);
        System.out.printf("Actual total distance: %.8f%n", actualTotalDistance);
        System.out.printf("Difference: %.8f%n", Math.abs(totalCalculatedDistance - actualTotalDistance));


    }
}
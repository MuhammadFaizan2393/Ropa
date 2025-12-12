package helper;

import java.time.Duration;
import java.time.Instant;

public class DistanceChunkCalculator {

    public static class ChunkResult {
        public Instant startTime;
        public Instant endTime;
        public double startDistance;
        public double endDistance;
        public double distanceCovered;
        public long durationSeconds;

        public ChunkResult(Instant startTime, Instant endTime, double startDistance, double endDistance) {
            this.startTime = startTime;
            this.endTime = endTime;
            this.startDistance = startDistance;
            this.endDistance = endDistance;
            this.durationSeconds = Duration.between(startTime, endTime).getSeconds();
            this.distanceCovered = endDistance - startDistance;
        }
    }

    public static ChunkResult[] calculateChunks(Instant point1, Instant point2,
                                                double distance1, double distance2,
                                                Instant splitPoint) {

        long totalSeconds = Duration.between(point1, point2).getSeconds();
        double totalDistanceDiff = distance2 - distance1;
        double ratePerSecond = totalDistanceDiff / totalSeconds;

        // Calculate distance at split point
        long secondsToSplit = Duration.between(point1, splitPoint).getSeconds();
        double distanceAtSplit = distance1 + (secondsToSplit * ratePerSecond);

        // Create chunk results
        ChunkResult chunk1 = new ChunkResult(point1, splitPoint, distance1, distanceAtSplit);
        ChunkResult chunk2 = new ChunkResult(splitPoint, point2, distanceAtSplit, distance2);

        return new ChunkResult[]{chunk1, chunk2};
    }

    public static double calculateDistanceAtTime(Instant point1, Instant point2,
                                                 double distance1, double distance2,
                                                 Instant targetTime) {

        long totalSeconds = Duration.between(point1, point2).getSeconds();
        double totalDistanceDiff = distance2 - distance1;
        double ratePerSecond = totalDistanceDiff / totalSeconds;

        long secondsToTarget = Duration.between(point1, targetTime).getSeconds();
        return distance1 + (secondsToTarget * ratePerSecond);
    }

    public static void main(String[] args) {

        Instant point1 = Instant.parse("2025-10-05T07:58:36.224Z");
        Instant point2 = Instant.parse("2025-10-05T08:00:41.533Z");
        double distance1 = 18255958;
        double distance2 = 18256117;
//        Instant splitPoint = Instant.parse("2025-09-17T06:40:00.000Z");
        Instant virtualPoint = Instant.parse("2025-10-05T08:00:00.000Z");

        // Calculate chunks
        ChunkResult[] chunks = calculateChunks(point1, point2, distance1, distance2, virtualPoint);

        // Calculate virtual point distance
        double virtualDistance = calculateDistanceAtTime(point1, point2, distance1, distance2, virtualPoint);

        // Print results
        System.out.printf("Virtual Point (%s): Distance = %.2f%n%n", virtualPoint, virtualDistance);

        for (int i = 0; i < chunks.length; i++) {
            ChunkResult chunk = chunks[i];
            System.out.printf("Chunk %d:%n", i + 1);
            System.out.printf("  Time Range: %s to %s%n", chunk.startTime, chunk.endTime);
            System.out.printf("  Distance Range: %.2f to %.2f%n", chunk.startDistance, chunk.endDistance);
            System.out.printf("  Duration: %d seconds%n", chunk.durationSeconds);
            System.out.printf("  Distance Covered: %.2f%n%n", chunk.distanceCovered);
        }
    }
}
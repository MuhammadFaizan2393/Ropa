package helper;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class HarvestingTimeWindowCalculator {
    private static final int WINDOW_MINUTES = 30;

    public static CompletableFuture<Map<LocalDateTime, Duration>> getHarvestingByWindow(
            List<HarvestRecord> points) {

        return CompletableFuture.supplyAsync(() -> {
            Map<LocalDateTime, Duration> result = new HashMap<>();

            if (points.isEmpty()) return result;

            // Sort all points by time
            List<HarvestRecord> sortedRecords = points.stream()
                    .sorted(Comparator.comparing(HarvestRecord::getTime))
                    .collect(Collectors.toList());

            LocalDateTime onStart = null;
            double totalHarvestingDistance = 0.0;

            for (HarvestRecord record : sortedRecords) {
                if (record.isDepthGuidanceOn()) {
                    if (onStart == null) {
                        onStart = record.getTime();
                    }
                } else {
                    if (onStart != null) {
                        addIntervalToBuckets(onStart, record.getTime(), result);

                        // Calculate distance (simplified - would be async in real implementation)
                        double distance = calculateDistanceSync(onStart, record.getTime());
                        totalHarvestingDistance += distance;

                        onStart = null;
                    }
                }
            }

            // Handle case where it ends while still ON
            if (onStart != null) {
                LocalDateTime lastTime = sortedRecords.get(sortedRecords.size() - 1).getTime();
                LocalDateTime windowEnd = roundUpToNextHalfHour(lastTime);
                addIntervalToBuckets(onStart, windowEnd, result);

                double distance = calculateDistanceSync(onStart, windowEnd);
                totalHarvestingDistance += distance;
            }

            System.out.println(String.format("Total harvesting distance: %.2f m", totalHarvestingDistance));
            return result;
        });
    }

    private static void addIntervalToBuckets(LocalDateTime start, LocalDateTime end,
                                             Map<LocalDateTime, Duration> buckets) {

        LocalDateTime windowStart = roundDownToHalfHour(start);

        while (start.isBefore(end)) {
            LocalDateTime windowEnd = windowStart.plusMinutes(WINDOW_MINUTES);
            LocalDateTime sliceEnd = end.isBefore(windowEnd) ? end : windowEnd;

            Duration slice = Duration.between(start, sliceEnd);

            buckets.merge(windowStart, slice, Duration::plus);

            // Move to next window
            start = sliceEnd;
            windowStart = windowEnd;
        }
    }

    private static LocalDateTime roundDownToHalfHour(LocalDateTime time) {
        int minutes = time.getMinute();
        int roundedMinutes = (minutes / 30) * 30;
        return time.withMinute(roundedMinutes).withSecond(0).withNano(0);
    }

    private static LocalDateTime roundUpToNextHalfHour(LocalDateTime time) {
        return roundDownToHalfHour(time).plusMinutes(30);
    }

    // Simplified synchronous version for demonstration
    private static double calculateDistanceSync(LocalDateTime startTime, LocalDateTime endTime) {
        // Actual implementation would query the database
        return 0.0;
    }

    public static class HarvestingWindowResult {
        private Map<LocalDateTime, Duration> timeByWindow = new HashMap<>();
        private Map<LocalDateTime, Double> distanceByWindow = new HashMap<>();

        public Map<LocalDateTime, Duration> getTimeByWindow() { return timeByWindow; }
        public void setTimeByWindow(Map<LocalDateTime, Duration> timeByWindow) {
            this.timeByWindow = timeByWindow;
        }

        public Map<LocalDateTime, Double> getDistanceByWindow() { return distanceByWindow; }
        public void setDistanceByWindow(Map<LocalDateTime, Double> distanceByWindow) {
            this.distanceByWindow = distanceByWindow;
        }
    }
}
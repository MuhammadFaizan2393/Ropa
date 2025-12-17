package helper;

import java.time.Instant;

public class LoaderRecord {

        private final Instant time;
        private final boolean machinedriveon;
//        private final double truckconvspeed;
        private final double DistanceLoading;
        public LoaderRecord(Instant time, boolean machinedriveon, double DistanceLoading) {
            this.time = time;
            this.machinedriveon = machinedriveon;
            this.DistanceLoading = DistanceLoading;
//            this.truckconvspeed = truckconvspeed;
        }

        // Getters
        public Instant getTime() {
            return time;
        }

        public boolean ismachinedriveon() {
            return machinedriveon;
        }

        public double getDistanceLoading() {
            return DistanceLoading;
        }

}


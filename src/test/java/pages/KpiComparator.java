package pages;

import helper.KPIExtractor;
import java.util.*;

public class KpiComparator {

    private String start_date;
    private String end_date;
    private String Machine;

    public static class ComparisonResult {
        public final StringBuilder passedResults;
        public final StringBuilder failedResults;

        public final List<String> passed;
        public final List<String> failed;

        public ComparisonResult(StringBuilder passedResults, StringBuilder failedResults,
                                List<String> passed, List<String> failed) {
            this.passedResults = passedResults;
            this.failedResults = failedResults;
            this.passed = passed;
            this.failed = failed;

        }
    }

    public void SetDateMachine(String start, String end,String Machine) {
        this.start_date = start;
        this.end_date = end;
        this.Machine = Machine;
    }
    public ComparisonResult compareKpis(Map<String, String> stagingKpis,
                                        Map<String, String> websiteKpis,
                                        KPIExtractor kpiExtractor) {

        Map<String, String> normalizedWebsiteKpis = new HashMap<>();
        for (Map.Entry<String, String> entry : websiteKpis.entrySet()) {
            normalizedWebsiteKpis.put(kpiExtractor.normalizeKey(entry.getKey()), entry.getValue());
        }

        List<String> passed = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        StringBuilder passedResults = new StringBuilder("✅ Passed KPI Comparisons:\n Machine :"+Machine +"\n Start Date:"+start_date+"\n End Date:"+end_date);
        StringBuilder failedResults = new StringBuilder("❌ Failed KPI Comparisons:\n Machine :"+Machine +"\n Start Date:"+start_date+"\n End Date:"+end_date);

        String header = String.format("| %-30s | %-22s | %-22s |\n", "KPI Name", "Prod Staging Value", "Rconnect.Top Value");
        String separator = String.format("|%s|%s|%s|\n",
                repeat("-", 32), repeat("-", 24), repeat("-", 24));

        passedResults.append(header).append(separator);
        failedResults.append(header).append(separator);

        for (Map.Entry<String, String> entry : stagingKpis.entrySet()) {
            String originalKey = entry.getKey();
            String normalizedKey = kpiExtractor.normalizeKey(originalKey);
            String stagingVal = entry.getValue();
            String websiteVal = normalizedWebsiteKpis.getOrDefault(normalizedKey, "N/A");

            String row = String.format("| %-30s | %-22s | %-22s |\n", originalKey, stagingVal, websiteVal);

            if (Objects.equals(stagingVal, websiteVal)) {
                passed.add(row.trim());
                passedResults.append(row);
            } else {
                failed.add(row.trim());
                failedResults.append(row);
            }
        }

        return new ComparisonResult(passedResults, failedResults, passed, failed);
    }

    private String repeat(String str, int times) {
        return String.join("", Collections.nCopies(times, str));
    }
}

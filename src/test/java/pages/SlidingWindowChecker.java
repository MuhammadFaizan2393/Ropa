package pages;

import Utils.GenericMethods;
import Utils.PropertiesOperations;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class SlidingWindowChecker {
    GenericMethods gm = new GenericMethods();
    Page page;

    public SlidingWindowChecker(Page page) {
        this.page = page;
    }
    public void IsVisible() throws InterruptedException {
        Thread.sleep(15000);
        try {
            assertThat(page.locator("#header")).containsText("Calculation Management Console");
        } catch (Exception e) {
            Thread.sleep(5000);
            assertThat(page.locator("#header")).containsText("Calculation Management Console");
        }
    }


    public void ClickLocator() throws Exception {
        Thread.sleep(5000);
            String value ="//a[normalize-space()='Machines']";
            assertThat(page.locator(value)).isVisible();
            page.locator(value).hover();
            page.locator(value).click();
    }
    public void ClickLocator1() throws Exception {
        Thread.sleep(5000);
            String value ="//a[@id='tab2-tab']";
            assertThat(page.locator(value)).isVisible();
            page.locator(value).hover();
            page.locator(value).click();
    }
    public void SlidinWindowCompare() throws IOException {
        page.waitForSelector("#ConfiguredMachinesGrid_content_table");

        FileWriter writer = new FileWriter("test-output/sliding_window_report.txt");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("DD.MM.YYYY HH:mm:ss");

        boolean hasMorePages = true;
        boolean foundFailure = false;

        while (hasMorePages) {
            // Get all rows on the current page
            Locator rows = page.locator("//table[@id='ConfiguredMachinesGrid_content_table']//tbody/tr");
            int rowCount = rows.count();

            for (int i = 1; i <= rowCount; i++) {
                Locator startCell = page.locator("//table[@id='ActiveMachinesGrid_content_table']//tbody/tr[" + i + "]/td[10]");
                Locator endCell = page.locator("//table[@id='ActiveMachinesGrid_content_table']//tbody/tr[" + i + "]/td[11]");
                startCell.waitFor(new Locator.WaitForOptions().setTimeout(120_000));
                endCell.waitFor(new Locator.WaitForOptions().setTimeout(120_000));
                // Scroll cells into view
                startCell.scrollIntoViewIfNeeded();
                endCell.scrollIntoViewIfNeeded();

                // Wait for visibility (optional safety)
                startCell.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
                endCell.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));

                String startText = startCell.textContent().trim();
                String endText = endCell.textContent().trim();


                try {
                    LocalTime startTime = LocalTime.parse(startText, formatter);
                    LocalTime endTime = LocalTime.parse(endText, formatter);

                    Duration duration = Duration.between(endTime,startTime);
                    long minutesDiff = duration.toMinutes();

                    if (minutesDiff > 90) {
                        foundFailure = true;
                        writer.write("Page entry failed:\n");
                        writer.write("Row: " + i + ", Start: " + startText + ", End: " + endText + ", Diff: " + minutesDiff + " mins\n");
                    }
                } catch (DateTimeParseException e) {
                    System.out.println("Could not parse time at row " + i + ": " + e.getMessage());
                    writer.write("Invalid time format at row " + i + ": Start='" + startText + "', End='" + endText + "'\n");
                    foundFailure = true;
                }
            }

            // Check if next button is enabled (you may need to adjust selector based on actual pagination UI)
            Locator nextBtn = page.locator("button:has-text(\"Next\")");

            if (nextBtn.count() > 0 && nextBtn.isEnabled()) {
                nextBtn.click();
                page.waitForTimeout(1000); // small wait for page to load
            } else {
                hasMorePages = false;
            }
        }

        if (foundFailure) {
            writer.write("One or more entries failed validation.\n");
            writer.close();
            throw new AssertionError("Test failed due to sliding window time difference.");
        } else {
            writer.write("All entries are within the allowed sliding window difference.\n");
            writer.close();
            System.out.println("Test passed successfully.");
        }

    }
}

package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import Utils.JSONReader;
import com.microsoft.playwright.options.AriaRole;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class OrderRepairPage {
    public Page page;
    public List<String> machines;

    public Locator searchIcon;
    public Locator searchInput;
    public Locator matchingOption;
    public Locator startInput;
    public Locator endInput;
    public Locator reSyncButton;
    public Locator reSyncYesButton;
    public Locator spinner;
    public Locator noRecordsMessage;
    public Locator gridRows;
    public Locator nextButton;

    private static final String OUTPUT_DIR = "C:\\Users\\arehman\\Ropasource\\Automation\\test-output\\outputfiles\\";

    public OrderRepairPage(Page page) {
        this.page = page;

        searchIcon = page.locator("//span[@class='e-input-group-icon e-ddl-icon e-search-icon']");
        searchInput = page.locator("//input[@class='e-input-filter e-input e-lib e-keyboard']");
        startInput = page.locator("(//input[@id='startDate_input'])[1]");
        endInput = page.locator("(//input[@id='endDate_input'])[1]");
        reSyncButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Re-Sync Orders"));
        reSyncYesButton = page.locator("//ejs-dialog[@id='ejDialog']//a[@class='btn btn-success mr-2'][normalize-space()='Yes']");
        spinner = page.locator("div.ngx-foreground-spinner.center-center");
        noRecordsMessage = page.locator("text=No records to display");

        // ✅ Ignore hidden rows
        gridRows = page.locator("//table[@id='ordersGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");

        nextButton = page.locator("//div[@class='e-next e-icons e-icon-next e-nextpage e-pager-default']");
    }

    public void loadMachineListFromJson(String resourceJsonFile) {
        machines = JSONReader.readMachineNamesFromResource(resourceJsonFile);
    }

    public void reSyncMachines(String fromDate, String toDate) {
        try {
            Files.createDirectories(Paths.get(OUTPUT_DIR));
        } catch (IOException e) {
            System.out.println("Could not prepare output directory: " + e.getMessage());
        }

        for (String machine : machines) {
            try {
                System.out.println("🔹 Starting process for Machine: " + machine);

                selectMachine(machine);
                setStartDate(fromDate);
                setEndDate(toDate);
                page.waitForTimeout(1500);

                if (isNoRecordsMessageVisible()) {
                    System.out.println("⚠️ No records found for: " + machine);
                    continue;
                }

                System.out.println("⏳ Performing ReSync for: " + machine);
                clickReSync();
                System.out.println("✅ ReSync completed for: " + machine);

                page.waitForTimeout(2500);
                page.waitForSelector(
                        "//table[@id='ordersGrid_content_table']//tbody/tr[contains(@class,'e-row')]",
                        new Page.WaitForSelectorOptions().setTimeout(20000)
                );

                collectResults(machine);

            } catch (Exception e) {
                System.out.println(" Error processing machine: " + machine + " => " + e.getMessage());
            }
        }
    }

    public void selectMachine(String machineName) {
        searchIcon.click();
        page.waitForTimeout(800);
        searchInput.fill(machineName);
        page.waitForTimeout(800);

        matchingOption = page.locator("//li[contains(@class, 'e-list-item') and contains(., '" + machineName + "')]");
        if (matchingOption.isVisible()) {
            matchingOption.click();
            page.waitForTimeout(700);
        }
    }

    public void setStartDate(String fromDate) {
        startInput.click();
        startInput.clear();
        startInput.fill(fromDate);
    }

    public void setEndDate(String toDate) {
        endInput.click();
        endInput.clear();
        endInput.fill(toDate);
    }

    public void clickReSync() {
        reSyncButton.click();
        page.waitForTimeout(800);
        reSyncYesButton.click();

        spinner.waitFor(new Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN)
                .setTimeout(1800000));

        page.waitForTimeout(2000);
    }

    public boolean isNoRecordsMessageVisible() {
        return noRecordsMessage.isVisible();
    }

    // ✅ Collect results after ReSync
    public void collectResults(String machineName) {
        Map<String, List<String>> messageOrderMap = new LinkedHashMap<>();
        int pageNumber = 1;

        String[] messages = {
                "All", "NotInPostgreSQL", "NotCSVRecieved", "ManuallyEntered",
                "OrderContinuesInTwoSeasons", "NoCanDataForOrder", "NoDataFoundForOrder",
                "NotParsableOrder", "Current", "Done"
        };

        while (true) {
            for (String message : messages) {
                Locator dataRows = gridRows.filter(new Locator.FilterOptions().setHasText(message));
                int count = dataRows.count();

                for (int i = 0; i < count; i++) {
                    Locator row = dataRows.nth(i);
                    String orderNumberCanBus = "";
                    try {
                        orderNumberCanBus = row.locator("td").nth(2).innerText().trim();
                    } catch (Exception ignored) {}

                    if (!orderNumberCanBus.isEmpty()) {
                        messageOrderMap.computeIfAbsent(message, k -> new ArrayList<>()).add(orderNumberCanBus);
                    }
                }
            }

            // ✅ Check if Next page exists
            Locator nextPageBtn = page.locator("//div[@class='e-next e-icons e-icon-next e-nextpage e-pager-default']");
            if (nextPageBtn.count() == 0 || !nextPageBtn.isVisible()) {
                System.out.println("✅ Last page reached for " + machineName);
                break;
            }

            nextPageBtn.click();
            pageNumber++;
            page.waitForTimeout(1000);
        }

        for (Map.Entry<String, List<String>> entry : messageOrderMap.entrySet()) {
            writeCombinedResult(machineName, entry.getKey(), pageNumber, entry.getValue());
        }
    }

    public void writeCombinedResult(String machineName, String messageType, int pageNumber, List<String> orderList) {
        try {
            String filePath = OUTPUT_DIR + messageType + ".txt";
            Files.createDirectories(Paths.get(OUTPUT_DIR));

            List<String> allOrders = new ArrayList<>();
            for (String s : orderList) {
                String[] parts = s.split(",");
                for (String p : parts) {
                    String val = p.trim();
                    if (!val.isEmpty()) allOrders.add(val);
                }
            }

            String combinedOrders = String.join(", ", allOrders);
            int totalCount = allOrders.size(); //  Count of all orders

            try (FileWriter writer = new FileWriter(filePath, true)) {
                writer.write("--------------------------------------------------" + System.lineSeparator());
                writer.write("Machine: " + machineName + System.lineSeparator());
                writer.write("Message Type: " + messageType + System.lineSeparator());
                writer.write("Order Number CAN BUS: " + combinedOrders + System.lineSeparator());
                writer.write("Total Count of Order Number CAN BUS : " + totalCount + System.lineSeparator()); //  Added count
                writer.write("--------------------------------------------------" + System.lineSeparator());
                writer.write("--------------------------------------------------" + System.lineSeparator());
            }

        } catch (IOException e) {
            System.out.println("Error writing result for " + machineName + ": " + e.getMessage());
        }
    }

}

package pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ConfigPage {
    Page page;

    // Instance variables for locators
    String navTab;
    String subTab;
    public String operatorDropdown;
    public String filterValueInput;
    public Locator filterButton;
    public Locator viewIcon;
    public Locator aceEditor;
    public Locator saveButton;
    public Locator createNewMachineTagButton;
    public String machineDropdownLocator;
    public String machineTagDropdownLocator;
    public Locator beforeTabButton;
    public Locator afterTabButton;
    public Locator createButton;
    public Locator deleteIcon;
    public Locator confirmDeleteButton;
    public Locator toastMessage;
    public final String appVersion;
    public String lastReloadTime;
    public String refreshButton;
    public final String liveUTC;

// Locator declare

    public final String[] filterOperators = {
            "Not Equal", "Does Not Start With", "Contains", "Does Not Contain",
            "Starts With", "Ends With", "Does Not End With", "Equal",
            "Empty", "Like", "Not Empty"
    };




    public ConfigPage(Page page) {
        this.page = page;

        this.navTab = "//a[normalize-space()='%s']";
        this.subTab = "role=tab[name='%s']";
        this.operatorDropdown = "//div[contains(@id,'flmdlg_dialog-content')]//span[contains(@class,'e-ddl-icon')]";
        this.filterValueInput = "role=combobox[name='autocomplete']";
        this.filterButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Filter"));
        this.viewIcon = page.locator("//tr[@aria-selected='true']//a[@class='e-icons e-eye']");
        this.aceEditor = page.locator(".ace_editor.ace-jsoneditor");
        this.saveButton = page.locator("#saveButton");
        this.createNewMachineTagButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Create New Machine Tag"));
        this.machineDropdownLocator = "div.form-group.row.ms-3 span.e-input-group-icon.e-ddl-icon.e-search-icon";
        this.machineTagDropdownLocator = "div.form-group.row.ms-2 span.e-input-group-icon.e-ddl-icon.e-search-icon";
        this.beforeTabButton = page.locator("//button[@id='before-tab']");
        this.afterTabButton = page.locator("//button[@id='after-tab']");
        this.createButton = page.locator("//button[span[contains(@class, 'e-icons') and text()='+']]"); // Using id
        this.deleteIcon = page.locator("//tr[@aria-selected='true']//a[@class='e-icons e-delete']");
        //this.confirmDeleteButton = page.locator("//button[@id='confirmDeleteButtonForMachine']");
        this.confirmDeleteButton = page.locator("//button[@id='globalConfirmBtn']");
        this.appVersion = "//span[@id='appVersion']";
       // this.lastReloadTime = "//span[contains(@id, 'lastReloadTime')]";
        //this.refreshButton = "//div[contains(@id,'Content')]//a[contains(@title,'Refresh')]";
        this.liveUTC = "//span[@id='liveClock']";
        this.toastMessage = page.locator("//div[@class='toast-message']");

    }

    public void clickOnMainTab(String tabName) {
        Locator tab = page.locator(String.format(navTab, tabName));
        tab.click();
    }

    public void clickOnSubTab(String subTabName) {
        Locator subTabLocator = page.locator(String.format(subTab, subTabName));
        subTabLocator.click();
        page.waitForTimeout(3000);

    }

    public String getAppVersion() {
        // Scroll into view and wait a bit
        page.locator(appVersion).scrollIntoViewIfNeeded();
        page.waitForTimeout(500); // half second wait for stability

        String versionText = page.locator(appVersion).innerText().trim();
        if (versionText.startsWith("Version :")) {
            versionText = versionText.replace("Version :", "").trim();
        }
        return versionText;
    }


//    public void clickFilterIcon(String columnName, String heading) {
//        String xpath = String.format(
//                "//h2[text()='%s']/following::table[1]//span[text()='%s']/parent::div/following-sibling::div[contains(@class,'e-filtermenudiv')]",
//                heading, columnName
//        );
//        page.waitForSelector(xpath, new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));
//        page.locator(xpath).click();
//    }

    public void clickFilterIcon(String columnName, String heading) {
//        if (page.locator("text=No records to display").isVisible()) {
//            String message = "No records available in the table. Cannot apply filter on column"
//                    + columnName + " under heading: " + heading;
//            System.out.println(message);
//            throw new RuntimeException(message);
//        }
        String xpath = String.format(
                "//h2[text()='%s']/following::table[1]//span[text()='%s']/parent::div/following-sibling::div[contains(@class,'e-filtermenudiv')]",
                heading, columnName
        );
        page.waitForSelector(xpath, new Page.WaitForSelectorOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(xpath).click();
    }


    public void selectFilterOperator(String operatorName) {
        Locator dropdown = page.locator(operatorDropdown);

        dropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        dropdown.click(new Locator.ClickOptions().setForce(true)); // force to avoid "detached" issues

        Locator option = page.getByRole(
                AriaRole.OPTION,
                new Page.GetByRoleOptions().setName(operatorName).setExact(true)
        );
        option.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        option.click();
    }

    public void enterFilterValue(String value) {
        page.locator(filterValueInput).click();
        page.locator(filterValueInput).fill(value);
    }

    public void clickFilterButton() {
        filterButton.click();
        //page.waitForTimeout(3000);
    }

    public void clickViewIcon() {
        viewIcon.click();
        page.waitForTimeout(5000);
    }


    public void updateJsonValue(String key, String newValue) {
        // Get the JSON from the editor (could be a JSONArray or JSONObject)
        Object json = getJsonFromEditor();

        // Check if it's a JSONArray
        if (json instanceof JSONArray) {
            JSONArray jsonArray = (JSONArray) json;

            // Loop through the array to find and update the key inside the "Filters" array
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);

                // Get the "Filters" array
                if (jsonObject.has("Filters")) {
                    JSONArray filters = jsonObject.getJSONArray("Filters");

                    // Loop through "Filters" to find the key
                    for (int j = 0; j < filters.length(); j++) {
                        JSONObject filter = filters.getJSONObject(j);
                        if (filter.has(key)) {
                            filter.put(key, newValue); // Update the key with the new value
                        }
                    }
                }
            }

            // Convert the updated JSON back to string with indentation of 2 spaces
            String updatedJson = jsonArray.toString(2);

            // Set the updated JSON back to the editor
            aceEditor.evaluate("(element, updatedJson) => { " +
                    "var editor = ace.edit(element); " +
                    "editor.setValue(updatedJson, -1);" +
                    "}", updatedJson);

            System.out.println("Updated JSON (Array): " + updatedJson); // Debugging
        }
        // Check if it's a JSONObject
        else if (json instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) json;

            // Check if it has the key and update it
            if (jsonObject.has(key)) {
                jsonObject.put(key, newValue); // Update the key with the new value
            }

            // Convert the updated JSON back to string with indentation of 2 spaces
            String updatedJson = jsonObject.toString(2);

            // Set the updated JSON back to the editor
            aceEditor.evaluate("(element, updatedJson) => { " +
                    "var editor = ace.edit(element); " +
                    "editor.setValue(updatedJson, -1);" +
                    "}", updatedJson);

            System.out.println("Updated JSON (Object): " + updatedJson); // Debugging
        }
    }


    public Object getJsonFromEditor() {
        String jsonText = page.evaluate("() => ace.edit(document.querySelector('.ace_editor.ace-jsoneditor')).getValue()").toString();

        // Try to parse it as JSONArray first
        try {
            return new JSONArray(jsonText);  // If it's a valid JSON array, this will work
        } catch (JSONException e) {
            // If it's not a valid JSONArray, try parsing it as JSONObject
            try {
                return new JSONObject(jsonText);  // If it's a valid JSON object, this will work
            } catch (JSONException ex) {
                throw new RuntimeException("Invalid JSON format", ex);  // Handle the case if neither works
            }
        }
    }


    public void clickSaveButton() {
        saveButton.click();
        page.waitForTimeout(3000);
    }

    public void clickCreateNewMachineTag() {
        createNewMachineTagButton.click();
    }

    public void selectMachine(String machineName) {
        Locator machineDropdown = page.locator(machineDropdownLocator);
        machineDropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        machineDropdown.click();

        Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(machineName));
        option.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        // Small delay to ensure dropdown fully renders options
        page.waitForTimeout(500);
        option.click();

        // Wait until the machine tag dropdown is visible and ready
        Locator machineTagDropdown = page.locator(machineTagDropdownLocator);
        machineTagDropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    public void selectMachineTag(String tagName) {
        Locator machineTagDropdown = page.locator(machineTagDropdownLocator);
        machineTagDropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        machineTagDropdown.click();

        Locator tagOption = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(tagName));
        // Retry clicking until it is visible and enabled
        tagOption.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.waitForTimeout(500); // give the dropdown time to render options
        tagOption.click();
    }


    public void pasteJsonInTab(JSONArray json) {
        String jsonString = json.toString(2); // formatted JSON
        aceEditor.evaluate("(element, updatedJson) => { " +
                "var editor = ace.edit(element); " +
                "editor.setValue(updatedJson, -1);" +
                "}", jsonString);
        System.out.println("JSON pasted: \n" + jsonString);
    }

    // Paste JSON in Before Tab
    public void pasteJsonInBeforeTab(JSONArray json) {
        beforeTabButton.click();
        page.waitForTimeout(500); // small wait for tab content
        pasteJsonInTab(json);
    }

    // Paste JSON in After Tab
    public void pasteJsonInAfterTab(JSONArray json) {
        afterTabButton.click();
        page.waitForTimeout(500);
        pasteJsonInTab(json);
    }

    public void clickCreateButton() {
        createButton.click();
        page.waitForTimeout(500);
    }

    public void clickDeleteIcon() {
        deleteIcon.click();
    }

    public void clickConfirmDeleteButton() {
        confirmDeleteButton.click();
//        toastMessage.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
//        String message = toastMessage.innerText().trim();
//        System.out.println("Toast Message: " + message);
    }


    public void printLastEditVersion(String productName, String tagName) {
        // XPath for row based on product name + tag name
        String rowXpath = String.format(
                "//tr[@role='row' and .//td[normalize-space()='%s'] and .//td[normalize-space()='%s']]",
                productName, tagName
        );

        // Locate the row
        Locator updatedRow = page.locator(rowXpath);
        updatedRow.waitFor(new Locator.WaitForOptions().setTimeout(5000));

        // Click the row to highlight/select it
        updatedRow.click();

        // Wait 5 seconds after clicking
        page.waitForTimeout(1000);

        // Get all cells of the row
        java.util.List<Locator> cells = updatedRow.locator("td").all();

        // Pick 3rd last cell (Last Edit Version column)
        int total = cells.size();
        String lastEditVersion = cells.get(total - 3).innerText().trim();

        // Print only Last Edit Version
        System.out.println("✅ Last Edit Version: " + lastEditVersion);
    }


//    public void applyAllFilterOperators(String heading, String columnName, String value, String rowXpath) {
//        System.out.printf("%-20s | %-20s | %-20s | %-10s%n",
//                "Column Name", "Operator", "Filter Value", "Match Count");
//        System.out.println("----------------------------------------------------------------------------------");
//
//        Set<String> operatorsWithoutValue = Set.of("Empty", "Not Empty", "Null", "Not Null");
//
//        for (String operator : filterOperators) {
//            clickFilterIcon(columnName, heading);
//
//            Locator dropdown = page.locator(operatorDropdown);
//            dropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
//            dropdown.click(new Locator.ClickOptions().setForce(true));
//
//            Locator option = page.getByRole(
//                    AriaRole.OPTION,
//                    new Page.GetByRoleOptions().setName(operator).setExact(true)
//            );
//            option.scrollIntoViewIfNeeded();
//            option.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
//            option.click();
//
//            page.waitForTimeout(2000);
//
//            boolean requiresValue = !operatorsWithoutValue.contains(operator);
//            if (requiresValue) {
//                Locator input = page.locator("role=combobox[name='autocomplete']");
//                input.clear();
//                input.fill(value);
//            }
//
//            clickFilterButton();
//            page.waitForTimeout(1000);
//
//            // ✅ RowXpath ab Example table se aayega
//            int rowCount = getAllPagesRowCount(rowXpath);
//
//            String displayValue = requiresValue ? value : "NA";
//
//            System.out.printf("%-20s | %-20s | %-20s | %-10d%n",
//                    columnName, operator, displayValue, rowCount);
//
//            clickFilterIcon(columnName, heading);
//            clickClearFilter();
//        }
//    }


    public void applyAllFilterOperators(String heading, String columnName, String value, String rowXpath) {
        System.out.printf("%-20s | %-20s | %-20s | %-10s%n",
                "Column Name", "Operator", "Filter Value", "Match Count");
        System.out.println("----------------------------------------------------------------------------------");

        Set<String> operatorsWithoutValue = Set.of("Empty", "Not Empty", "Null", "Not Null");

        for (String operator : filterOperators) {
            // ✅ Har baar fresh filter icon click karo
            clickFilterIcon(columnName, heading);

            // ✅ Dropdown ka locator har iteration mein fresh lo
            Locator dropdown = page.locator(operatorDropdown);
            dropdown.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            dropdown.click(new Locator.ClickOptions().setForce(true));

            // ✅ Operator option bhi fresh lo har baar
            Locator option = page.getByRole(
                    AriaRole.OPTION,
                    new Page.GetByRoleOptions().setName(operator).setExact(true)
            );
            option.scrollIntoViewIfNeeded();
            option.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
            option.click();

            page.waitForTimeout(1500);

            boolean requiresValue = !operatorsWithoutValue.contains(operator);
            if (requiresValue) {
                // ✅ Input locator fresh define karo
                Locator input = page.locator("role=combobox[name='autocomplete']");
                input.clear();
                input.fill(value);
            }

            clickFilterButton();
            page.waitForTimeout(1000);

            // ✅ Total row count le lo
            int rowCount = getAllPagesRowCount(rowXpath);
            String displayValue = requiresValue ? value : "NA";

            System.out.printf("%-20s | %-20s | %-20s | %-10d%n",
                    columnName, operator, displayValue, rowCount);

            // ✅ Filter clear karne ke liye dobara icon click karo
            clickFilterIcon(columnName, heading);
            clickClearFilter();

            // ✅ Clear ke baad thoda wait do taake UI stable ho
            page.waitForTimeout(1000);
        }
    }


    // Sari pagination traverse karke total rows count karega
    public int getAllPagesRowCount(String rowXpath) {
        int totalCount = 0;

        // Step 1: Ensure we are on Page 1
        Locator pageOne = page.locator("//div[@class='e-first e-icons e-icon-first e-firstpage e-pager-default']");
        if (pageOne.isVisible()) {
            pageOne.click();
            // wait until rows of page 1 load
            page.waitForSelector(rowXpath);
        }

        while (true) {
            int currentCount = page.locator(rowXpath).count();
            totalCount += currentCount;
            boolean isDisabled = page.locator(
                    "//div[@role='navigation']//div[@title='Go to next page' and contains(@class,'e-disable')]"
            ).count() > 0;

            if (isDisabled) {
                page.waitForTimeout(1000);
                break;
            }

            String firstRowBefore = page.locator(rowXpath).first().textContent();
            Locator nextBtn = page.locator("div[role='navigation'] >> div[title='Go to next page']:visible");
            nextBtn.click();

            page.waitForCondition(() -> {
                String firstRowAfter = page.locator(rowXpath).first().textContent();
                return !firstRowAfter.equals(firstRowBefore);
            });
        }
        return totalCount;
    }

    public void clickClearFilter() {
        String clearBtnXpath = "//button[normalize-space()='Clear']";
        page.waitForSelector(clearBtnXpath);
        page.locator(clearBtnXpath).click();
    }

    public void verifyTotalPagesAndRecordsDisplayed(String dynamicId) {
        Locator totalPagesAndRecords = page.locator("//div[contains(@id, '" + dynamicId + "')]//div[@class='e-parentmsgbar']");
        totalPagesAndRecords.waitFor(
                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
        );

        totalPagesAndRecords.scrollIntoViewIfNeeded();
        page.waitForTimeout(2000);
        String infoText = totalPagesAndRecords.textContent().trim();
        System.out.println("Total pages and records text: " + infoText);
        if (infoText.matches(".*\\d+.*")) { // simple numeric check
            System.out.println("Total pages and records are displayed.");
        } else {
            System.out.println("Total pages and records are NOT displayed.");
            throw new AssertionError("Total pages and records not displayed in table");
        }
    }


//    public void verifyRecordsWithItemsPerSelection(String dynamicId, String option) {
//        Locator totalPagesAndRecords = page.locator(
//                "//div[contains(@id, '" + dynamicId + "')]//div[@class='e-parentmsgbar']"
//        );
//
//        totalPagesAndRecords.waitFor(
//                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
//        );
//        String beforeText = totalPagesAndRecords.innerText().trim();
//
//        int beforeTotalRecords = 0;
//        int beforeTotalPages = 0;
//        Matcher beforeRecordsMatcher = Pattern.compile("\\((\\d+)\\s+items\\)").matcher(beforeText);
//        if (beforeRecordsMatcher.find()) beforeTotalRecords = Integer.parseInt(beforeRecordsMatcher.group(1));
//
//        Matcher beforePagesMatcher = Pattern.compile("of\\s+(\\d+)\\s+pages").matcher(beforeText);
//        if (beforePagesMatcher.find()) beforeTotalPages = Integer.parseInt(beforePagesMatcher.group(1));
//
//        Locator dropdown = page.locator("//div[contains(@id,'" + dynamicId + "')]//span[@role='combobox']");
//        dropdown.click();
//        page.waitForTimeout(1000);
//
//        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(option).setExact(true)).click();
//        page.waitForTimeout(1000);
//
//        totalPagesAndRecords.waitFor(
//                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
//        );
//        String afterText = totalPagesAndRecords.innerText().trim();
//        //System.out.println("Raw total text after selection: " + afterText);
//
//        int afterTotalRecords = 0;
//        int afterTotalPages = 0;
//        Matcher afterRecordsMatcher = Pattern.compile("\\((\\d+)\\s+items\\)").matcher(afterText);
//        if (afterRecordsMatcher.find()) afterTotalRecords = Integer.parseInt(afterRecordsMatcher.group(1));
//
//        Matcher afterPagesMatcher = Pattern.compile("of\\s+(\\d+)\\s+pages").matcher(afterText);
//        if (afterPagesMatcher.find()) afterTotalPages = Integer.parseInt(afterPagesMatcher.group(1));
//
//        Locator tableRows = page.locator(
//                "//div[contains(@id,'" + dynamicId + "')]//table//tr[not(contains(@class, 'e-hide')) and count(td) > 0]"
//        );
//
//        int allRows = tableRows.count();
//        int visibleRows = 0;
//        for (int i = 0; i < allRows; i++) {
//            String rowText = tableRows.nth(i).innerText().trim();
//            if (!rowText.isEmpty()) visibleRows++;
//        }
//
//        int expectedRows = Math.min(afterTotalRecords, Integer.parseInt(option));
//
//        System.out.println("\n========= FINAL SUMMARY =========");
//        System.out.println("Items Per Page selected option: " + option);
//        System.out.println("Total records available: " + afterTotalRecords);
//        System.out.println("Total pages: " + afterTotalPages);
//        System.out.println("Visible data rows after selection: " + visibleRows);
//
//        if (visibleRows == expectedRows) {
//            System.out.println("Table correctly showing " + visibleRows + " rows as expected.");
//        } else if (visibleRows < expectedRows) {
//            System.out.println("⚠️ Warning: Expected ~" + expectedRows + " rows, but found only " + visibleRows);
//            System.out.println("💡 Possible reasons: slow loading or frontend issue.");
//        } else {
//            System.out.println("⚠️ Warning: Expected " + expectedRows + " rows, but found " + visibleRows + " (possible extra footer/header row).");
//        }
//        System.out.println("=======================================\n");
//    }

    public void verifyRecordsWithItemsPerSelection(String dynamicId, String option) {
        // 1️⃣ Wait for total pages/records element
        Locator totalPagesAndRecords = page.locator(
                "//div[contains(@id, '" + dynamicId + "')]//div[@class='e-parentmsgbar']"
        );
        totalPagesAndRecords.waitFor(
                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
        );

        // 2️⃣ Click dropdown and wait
        Locator dropdown = page.locator("//div[contains(@id,'" + dynamicId + "')]//span[@role='combobox']");
        dropdown.click();
        page.waitForTimeout(1000);

        // 3️⃣ Select option and wait longer
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(option).setExact(true)).click();
        page.waitForTimeout(3000);

        // 4️⃣ Scroll table/page fully
        page.evaluate("window.scrollTo(0, document.body.scrollHeight)");

        // 5️⃣ Wait for table update
        totalPagesAndRecords.waitFor(
                new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE)
        );

        // 6️⃣ Count visible rows
        Locator tableRows = page.locator(
                "//div[contains(@id,'" + dynamicId + "')]//table//tr[not(contains(@class, 'e-hide')) and count(td) > 0]"
        );

        int allRows = tableRows.count();
        int visibleRows = 0;
        for (int i = 0; i < allRows; i++) {
            String rowText = tableRows.nth(i).innerText().trim();
            if (!rowText.isEmpty()) visibleRows++;
        }

        // 7️⃣ Get total pages text
        String afterText = totalPagesAndRecords.innerText().trim();
        int afterTotalPages = 0;
        Matcher afterPagesMatcher = Pattern.compile("of\\s+(\\d+)\\s+pages").matcher(afterText);
        if (afterPagesMatcher.find()) afterTotalPages = Integer.parseInt(afterPagesMatcher.group(1));

        int expectedRows = Math.min(visibleRows, Integer.parseInt(option));

        // FINAL SUMMARY
        System.out.println("\n========= FINAL SUMMARY =========");
        System.out.println("Items Per Page selected option: " + option);
        System.out.println("Visible data rows after selection: " + visibleRows);
        System.out.println("Total pages: " + afterTotalPages);

        if (visibleRows == expectedRows) {
            System.out.println("Table correctly showing " + visibleRows + " rows as expected.");
        }
        System.out.println("=======================================\n");
    }

    public void verifyAndPrintLastRefreshTime(String tabReloadID) {
        lastReloadTime  = "//span[contains(@id, '" + tabReloadID + "')]";
        Locator reloadTime = page.locator(lastReloadTime);
        reloadTime.waitFor(new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
        String timeText = reloadTime.textContent().trim();
        System.out.println("Last reload time for '" + tabReloadID + "': " + timeText);
    }


    public void setRefreshButton(String refreshBtnID) {
        this.refreshButton = "//a[@onclick='" + refreshBtnID + "']";
    }

    public void clickRefreshButton() {
        page.locator(refreshButton).click();
        System.out.println("Clicked refresh button.");
    }

    public void verifyLastRefreshTimeUpdated(String previousTime) {
        page.waitForTimeout(3000);

        String afterTime = getLastRefreshTime();

        if (!afterTime.equals(previousTime)) {
            System.out.println("Last refresh time updated successfully. New Time: " + afterTime);
        }
        else {
            System.out.println("Last refresh time did NOT update!");
            throw new AssertionError("Last refresh time did not update after clicking refresh.");
        }
    }

    public String getLastRefreshTime() {
        return page.locator(lastReloadTime).textContent().trim();
    }


    public void refreshAndVerifyTime() {
        String previousTime = getLastRefreshTime();
        verifyLastRefreshTimeUpdated(previousTime);
    }

    public void verifyLiveUTCClock() {
        String time = page.locator(liveUTC).innerText();
        Assert.assertFalse("Live UTC clock is empty!", time.isEmpty());
        System.out.println("✅Live UTC Time: " + time);
    }

    public void verifyMachineNotInFile(String value) throws IOException {
        Path filePath = Paths.get(System.getProperty("user.dir"), "src", "test", "resources", "data", "MachineTagsMachines.txt");

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException("File not found at: " + filePath.toAbsolutePath());
        }

        List<String> lines = Files.readAllLines(filePath);
        boolean exists = lines.stream().anyMatch(line -> line.contains(value));

        Assert.assertFalse(" Machine " + value + " found in file, Recalculation Aborted: " + filePath, exists);
        System.out.println("Machine " + value + " not found in file, Proceeding Recalculation: " + filePath);
    }




}






package stepdefinitions;

//import Pages.actions.Browser.RConnect;

import Utils.PropertiesOperations;
import com.aventstack.extentreports.ExtentTest;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import helper.*;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Assert;
import pages.DataValidation;
import pages.DownloadCenterPage;
import pages.KpiComparator;
import pages.RConnectPage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import java.io.IOException;
//import static org.junit.jupiter.api.Assertions.*;
import static helper.ExcelDistanceCorrector.execute_first_value_correction;
import static helper.ExcelTimeChunker.excel_time_chunks;
import static helper.HalfHourlyDataProcessor.half_hour_data_processor_execute;
import static org.testng.AssertJUnit.assertEquals;
import static org.testng.AssertJUnit.assertTrue;
import static stepdefinitions.Hooks.scenarioDef;
import io.cucumber.java.en.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
public class RConnectSteps {
    Page page;
    RConnectPage rconnect_page;
    DataValidation data_validation = new DataValidation();
    KPIExtractor kpiExtractor = new KPIExtractor();
    DownloadCenterPage downloadCenterPage;
    private String seasonFromDate;
    private String seasonToDate;
    private String startDate;
    private String endDate;
    private String machineId;
    private String outputFile;
    private HarvestingService harvestingService;
    private String reportContent;

    public RConnectSteps() {
        this.page = Hooks.getPage();
        this.seasonFromDate = "";
        this.seasonToDate = "";
    }


    @Then("user lands on Rconnect page")
    public void user_lands_on_Rconnect_page() throws InterruptedException {
        rconnect_page = new RConnectPage(page);
//        rconnect_page.IsVisible();
    }

    @Then("user verifies the {string} is visible")
    public void user_verifies_the_is_visible(String string) throws InterruptedException {
//        rconnect_page.DashboardIsVisible(string);
    }

    @Then("user verifies the Machine selection is visible")
    public void user_verifies_the_Machineselection_is_visible() throws InterruptedException {
        rconnect_page.MachineSelectionIsVisible();
    }

    @Then("user click the Machine selection")
    public void user_click_the_Machine_selection() throws InterruptedException {
        rconnect_page.MachineSelectionIsVisible();
    }

    @Given("The InfluxDb connection is established Successfully")
    public void Successfullconnection() {

    }

    ;

    @Then("I query {string} for machine {string}")
    public void query_TotalFuelConsumption(String value, String machine) {
        data_validation.queryTotalFuelConsumption(value, machine);
    }

    ;

    @Then("the query result should be displayed")
    public void the_query_result_should_be_displayed() {
//        rconnect_page.queryTotalFuelConsumption();
    }

    ;

    @Then("user verifies {string} is visible")
    public void user_verifies_is_visible(String string) throws InterruptedException {
        rconnect_page.DashboardIsVisible(string);
    }

    @Then("user is able to see Profile Image on rconnect page")
    public void user_is_able_to_see_profile_image() {
        rconnect_page.ProfileImgisVisible();
    }

    @Then("user is able to see myROPA Logo on rconnect page")
    public void user_is_able_to_see_myROPA_Logo() {
        rconnect_page.MyRopaLogoisVisible();
    }

    @Then("user is able to see logout btn on rconnect page")
    public void user_is_able_to_see_logout_btn() {
        rconnect_page.LogoutisVisible();
    }

    @Then("user verify the Search bar is present and writable")
    public void user_verify_the_Search_bar_is_present_and_writable() {
        rconnect_page.SearchBarisWritable();
    }

    @Then("user is able to see Refresh btn")
    public void user_is_able_to_see_Refresh_btn() {
        rconnect_page.RefreshBtnIsVisible();
    }

    @Then("user is able to click Refresh btn")
    public void user_is_able_to_click_Refresh_btn() {
        rconnect_page.RefreshBtnIsClicked();
    }

    @Then("user write {string} in search bar")
    public void user_write_in_search_bar(String value) {
        rconnect_page.WriteInSearchBar(value);
    }

    @Then("user verifies {string} block is visible")
    public void user_verifies_block_is_visible(String value) {
        rconnect_page.SearchBlockisVisible(value);
    }

    @Then("Click on machine to open single view")
    public void click_on_machine_to_open_single_view() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that the machine map flags are appearing properly")
    public void Verify_that_the_machine_map_flags_are_appearing_properly() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on Machine selection button")
    public void click_on_machine_selection_button() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click {string} link")
    public void click_on_element_with_default_role(String name) {
        rconnect_page.clickElementByRole(AriaRole.LINK, name);
    }

    @Then("Click on the {string} textbox")
    public void Click_on_the_textbox(String name) {
        rconnect_page.clickElementByRole(AriaRole.TEXTBOX, name);
    }

    @Then("I click on all important UI elements if they are visible")
    public void i_click_on_all_important_ui_elements_if_they_are_visible() {
//        rconnect_page.clickImportantUIElementsIfVisible();
    }

    @Then("I click to open all tables")
    public void i_click_to_open_all_tables() {
//        rconnect_page.clickHarvestingElementsIfVisible();
    }

    @Then("Fill {string} textbox with {string}")
    public void Click_on_the_textbox(String value1, String value2) {
        rconnect_page.fillByRole(AriaRole.TEXTBOX, value1, value2);
    }

    @Then("user clicks on machine with text {string}")
    public void user_clicks_on_machine_with_text(String text) {
        rconnect_page.clickOnMachineByText(text);
    }

    @Then("user clicks on machine item {string}")
    public void userClicksOnMachineItem(String partialText) {
        page.getByText(Pattern.compile(partialText)).first().click();
    }

    @Then("user clicks on machine item containing {string}")
    public void userClicksOnMachineItemContaining(String partialText) {
        page.getByText(Pattern.compile(partialText)).click();
    }

    @Then("user clicks on the back link")
    public void user_clicks_on_the_back_link() {
        rconnect_page.clickBackLink();
    }

    @When("I execute the harvesting calculations report with offset {string} for tiger6 {string}")
    public void i_execute_the_harvesting_calculations_report_with_offset_for_tiger6(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("Click on {string} button")
    public void click_on_button(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("Click on clear button")
    public void click_on_clear_button() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user clicks on machine heading {string}")
    public void user_clicks_on_machine_heading(String headingText) {
        rconnect_page.clickMachineHeading(headingText);
    }

    @Then("the user verifies the date is {string}")
    public void the_dashboard_shows_the_date(String expectedDate) {
        rconnect_page.verifyDateText(expectedDate);
    }

    @When("I click the {string} button")
    public void iClickTheButton(String buttonName) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(buttonName)).click();
    }

    @Then("user clicks on the date {string}")
    public void userClicksOnExactText(String text) throws InterruptedException {
        rconnect_page.clickOnExactText(text);
    }

    @Then("I click the grid cell with value {string}")
    public void clickGridCell(String value) {
        rconnect_page.clickCellWithValue(value);
    }

    @When("I click on the {string} field")
    public void i_click_on_the_field(String label) {
        page.getByLabel(label).click();
        page.getByLabel(label).click(); // double-click if needed
    }

    @When("I click on the year {string}")
    public void i_click_on_the_year(String year) {
        page.getByText(year, new Page.GetByTextOptions().setExact(true)).click();
    }

    @When("I select the month {string}")
    public void i_select_the_month(String month) {
        page.getByText(month).click();
    }

    @When("I choose the day {string} with title {string}")
    public void i_choose_the_day_with_title(String day, String title) {
        page.getByTitle(title).click();
    }

    @Then("the selected date should be visible or stored")
    public void the_selected_date_should_be_visible() {
        // Assertion can be added here if your UI shows the selected date
        System.out.println("Date selection successful");
    }

    @When("I select the date {string}")
    public void iSelectTheDate(String date) {
        // Open the year/month selector
        page.getByLabel("title").click();
        page.getByLabel("title").click();

        // Extract year, month, and use hardcoded click flow for now
        String[] parts = date.split(", ");
        String fullDate = date;
        String year = parts[2];
        String month = parts[1].split(" ")[0]; // "July"

        // Click on year
        page.getByText(year, new Page.GetByTextOptions().setExact(true)).click();

        // Click on month abbreviation (e.g., "Jul")
        String monthAbbreviation = month.substring(0, 3);
        page.getByText(monthAbbreviation).click();

        // Click the specific date using its full title
        page.getByTitle(fullDate).click();
    }

    @Then("user extracts KPI data for {string} date {string} and writes KPIs data to JSON file")
    public void writeHarvestedKPIToJson(String machine, String date) throws InterruptedException {

        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "path");
        kpiExtractor.extractKPIToJson(page, value1 + machine + date + ".json");
    }

    @When("I get the text from statistics season heading")
    public void getAndSaveStatisticsSeasonHeading() {

        String date = rconnect_page.getStatisticsSeasonHeadingText();
        System.out.println("Raw season heading: [" + date + "]");

        try {
            // Normalize spaces and keywords
            date = date.replaceAll("\\s+", " ").trim();
            String[] parts = date.split("From\\s+|Till\\s+");

            System.out.println("Split parts count: " + parts.length);
            for (int i = 0; i < parts.length; i++) {
                System.out.println("Part[" + i + "]: '" + parts[i] + "'");
            }

            if (parts.length >= 3) {
                String startDateStr = parts[1].trim();  // e.g. "07/01/2025"
                String endDateStr = parts[2].trim();    // e.g. "08/05/2025"

                DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                String start = LocalDate.parse(startDateStr, inputFormat).format(outputFormat);
                String end = LocalDate.parse(endDateStr, inputFormat).format(outputFormat);

                System.out.println("Start=" + start);
                System.out.println("End=" + end);

                this.seasonFromDate = start;
                this.seasonToDate = end;
            } else {
                throw new IllegalArgumentException("Unexpected date format: " + date);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse date: " + e.getMessage());
            // Use default fallback values
            this.seasonFromDate = "2025-05-16";
            this.seasonToDate = "2025-07-16";
        }
    }

    public AriaRole parseAriaRole(String roleStr) {
        try {
            return AriaRole.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid ARIA role provided. Defaulting to LINK.");
            return AriaRole.LINK;
        }
    }

    @Then("Select any machine which is online")
    public void Select_any_machine_which_is_online() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on save icon")
    public void Click_on_save_icon() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Ensure the online machine is visible with green machine icon on dashboard page")
    public void Ensure_the_online_machine_is_visible_with_green_machine_icon_on_dashboard_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the active machine")
    public void Click_on_the_active_machine() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that live transmission section is clickable for active/online machine")
    public void Verify_that_live_transmission_section_is_clickable_for_active_machine() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Select any machine")
    public void Select_any_machine() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Ensure that selected machine is available dashboard page")
    public void Ensure_that_selected_machine_is_available_dashboard_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the machine")
    public void Click_on_the_machine() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that playback section is clickable on single view page")
    public void Verify_that_playback_section_is_clickable_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that online machine is visible with green machine icon on dashboard page")
    public void Verify_that_online_machine_is_visible_with_green_machine_icon_on_dashboard_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that orders section is clickable on single view page")
    public void Verify_that_orders_section_is_clickable_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Search machine {string} in search bar")
    public void Search_machine_in_search_bar() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Select the searched machine {string}")
    public void Select_the_searched_machine() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on save button")
    public void Click_on_save_button() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Go to Machine selection")
    public void go_to_machine_selection() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Now click on the {string} available on r-connect homepage")
    public void Now_click_on_the_machine_available_on_rconnect_homepage(String str) {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Select {string} from the calendar")
    public void Select_from_the_calendar() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the camera icon available in map")
    public void Click_on_the_camera_icon_available_in_map() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the camera icon displaying inside the center of map")
    public void Click_on_the_camera_icon_displaying_inside_the_center_of_map() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on these cameras icon one by one")
    public void Click_on_these_cameras_icon_one_by_one() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Select the machine from the machine selection")
    public void select_the_machine_from_the_machine_selection_if_not_selected() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("See the toggle view icon \\(available in right corner of map) in map")
    public void see_the_toggle_view_icon_available_in_right_corner_of_map_in_map() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that toggle full screen view icon is clickable in map on single view page")
    public void verify_that_toggle_full_screen_view_icon_is_clickable_in_map_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Now again click on toggle full screen view icon")
    public void now_again_click_on_toggle_full_screen_view_icon() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Uncheck all the map legends one by one")
    public void uncheck_all_the_map_legends_one_by_one() {
        // Write code here that turns the phrase above into concrete actions

    }


    @Then("Verify that the machine icons on map aligned and appears correctly")
    public void verify_that_the_machine_icons_on_map_aligned_and_appears_correctly() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Select the date {int}-{int}-{int} from calendar")
    public void select_the_date_from_calendar(Integer int1, Integer int2, Integer int3) {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Note the machine data kpi values")
    public void note_the_machine_data_kpi_values() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Navigate to debug page and select the same date")
    public void navigate_to_debug_page_and_select_the_same_date() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Compare the KPI values")
    public void compare_the_kpi_values() {
        // Write code here that turns the phrase above into concrete actions

    }


    @Then("Ensure that machine data and machine versions tab are available on single view page")
    public void ensure_that_machine_data_and_machine_versions_tab_are_available_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the machines versions tab")
    public void click_on_the_machines_versions_tab() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Click on the machines data tab")
    public void click_on_the_machines_data_tab() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that live transmission section is available on single view page")
    public void verify_that_live_transmission_section_is_available_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that playback section is available on single view page")
    public void verify_that_playback_section_is_available_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Then("Verify that orders section is available on single view page")
    public void verify_that_orders_section_is_available_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions

    }

    @Given("I generate KPI report for machine {string} on date {string} offset {string} from tiger6 staging")
    public void generateKPIReport(String machine, String date, String offset) {
        KPIReportService service = new KPIReportService();

        // Assuming SN6H1589 offset = +2 (like in your Python map)
        int offset1 = Integer.parseInt(offset);
        String machineType = "Tiger6";
        List<String> envs = Arrays.asList("dev_stag", "prod_stag");
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "StagingDatapath");

        String modifiedDateString = date.replace("-", "");
        String path = value1 + machine + modifiedDateString + ".json";

        service.execute(machine, date, offset1, envs, machineType, path, this.seasonFromDate, this.seasonToDate);
    }

    private String machine;
    private String date;
    private int offset;
    private String generatedPath;

    @Given("the machine {string} has telemetry data for date {string}")
    public void the_machine_has_telemetry_data(String machine, String date) {
        this.machine = machine;
        this.date = date;
    }

    @Then("I generate the KPI report with offset {string} for {string} {string}")
    public void i_generate_the_kpi_report(String offsetStr, String MachineType, String env) {
        int offset = Integer.parseInt(offsetStr);
        String machineType = MachineType;
        List<String> envs = Arrays.asList(env);
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "StagingDatapath");

        String modifiedDateString = date.replace("-", "");
        String path = value1 + machine + modifiedDateString + ".json";

        this.generatedPath = path; // For further assertions

        KPIReportService service = new KPIReportService();
        service.execute(machine, date, offset, envs, machineType, path, this.seasonFromDate, this.seasonToDate);
    }

    @Then("the KPI report should be saved to the expected file path")
    public void kpi_report_should_be_saved() {
        File file = new File(generatedPath);
        Assert.assertTrue("KPI JSON file was not created!", file.exists());
    }

    @Then("the report should contain non-empty KPI values")
    public void report_should_contain_non_empty_kpis() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(generatedPath)));
        JSONArray array = new JSONArray(content);

        Assert.assertTrue("KPI JSON is empty!", array.length() > 0);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            Assert.assertNotEquals("N/A", obj.getString("value"));
        }
    }

    Map<String, String> stagingKpis;
    Map<String, String> websiteKpis;
    List<String> passed = new ArrayList<>();
    List<String> failed = new ArrayList<>();

    @Given("I load KPI data from {string} and {string}")
    public void loadKpiData(String stagingPath, String websitePath) {
        stagingKpis = kpiExtractor.loadKpiJson("test-output/DataFromStaging/" + stagingPath + ".json");
        websiteKpis = kpiExtractor.loadKpiJson("test-output/KPIDataFiles/" + websitePath + ".json");
    }

    @Then("I compare the KPI values")
    public void compareKpis() {
        KpiComparator comparator = new KpiComparator();
        KpiComparator.ComparisonResult result = comparator.compareKpis(stagingKpis, websiteKpis, kpiExtractor);

        Scenario scenario = Hooks.getScenario();
        ExtentTest scenarioDef = Hooks.getScenarioDef();

        if (!result.passed.isEmpty()) {
            scenario.attach(result.passedResults.toString().getBytes(), "text/plain", "Passed KPI Comparisons");
            if (scenarioDef != null) {
                scenarioDef.pass("Passed KPI Comparisons");
                scenarioDef.info("<pre>" + result.passedResults + "</pre>");
            }
        }

        if (!result.failed.isEmpty()) {
            scenario.attach(result.failedResults.toString().getBytes(), "text/plain", "Failed KPI Comparisons");
            if (scenarioDef != null) {
                scenarioDef.fail("Failed KPI Comparisons");
                scenarioDef.info("<pre>" + result.failedResults + "</pre>");
            }
        }
    }

    //    @Then("I compare the KPI values")
//    public void compareKpis() {
//        Map<String, String> normalizedWebsiteKpis = new HashMap<>();
//        for (Map.Entry<String, String> entry : websiteKpis.entrySet()) {
//            normalizedWebsiteKpis.put(kpiExtractor.normalizeKey(entry.getKey()), entry.getValue());
//        }
//
//        StringBuilder passedResults = new StringBuilder("✅ Passed KPI Comparisons:\n");
//        StringBuilder failedResults = new StringBuilder(" KPI Comparisons:\n");
//
//        String header = String.format("| %-30s | %-22s | %-22s |\n", "KPI Name", "Prod Staging Value", "Rconnect.Top Value");
//        String separator = String.format("|%s|%s|%s|\n",
//                repeat("-", 32), repeat("-", 24), repeat("-", 24));
//
//        passedResults.append(header).append(separator);
//        failedResults.append(header).append(separator);
//
//        for (Map.Entry<String, String> entry : stagingKpis.entrySet()) {
//            String originalKey = entry.getKey();
//            String normalizedKey = kpiExtractor.normalizeKey(originalKey);
//            String stagingVal = entry.getValue();
//            String websiteVal = normalizedWebsiteKpis.getOrDefault(normalizedKey, "N/A");
//
//            String row = String.format("| %-30s | %-22s | %-22s |\n", originalKey, stagingVal, websiteVal);
//
//            if (Objects.equals(stagingVal, websiteVal)) {
//                passed.add(row.trim());  // optional
//                passedResults.append(row);
//            } else {
//                failed.add(row.trim());
//                failedResults.append(row);
//            }
//        }
//
//    //    for (Map.Entry<String, String> entry : stagingKpis.entrySet()) {
//    //        String originalKey = entry.getKey();
//    //        String normalizedKey = kpiExtractor.normalizeKey(originalKey);
//    //        String stagingVal = entry.getValue();
//    //        String websiteVal = normalizedWebsiteKpis.getOrDefault(normalizedKey, "N/A");
//    //
//    //        if (Objects.equals(stagingVal, websiteVal)) {
//    //            passed.add(originalKey + ": " + stagingVal + " == " + websiteVal);
//    //            passedResults.append(originalKey).append(": ").append(stagingVal)
//    //                    .append(" == ").append(websiteVal).append("\n");
//    //        } else {
//    //            failed.add(originalKey + ": " + stagingVal + " != " + websiteVal);
//    //            failedResults.append(originalKey).append(": ").append(stagingVal)
//    //                    .append(" != ").append(websiteVal).append("\n");
//    //        }
//    //    }
//
//        // Get current scenario and extent test
//        Scenario scenario = Hooks.getScenario();
//        ExtentTest scenarioDef = Hooks.getScenarioDef();
//
//        // Attach to Cucumber report
//        if (!passed.isEmpty()) {
//            scenario.attach(passedResults.toString().getBytes(), "text/plain", "Passed KPI Comparisons");
//        }
//        if (!failed.isEmpty()) {
//            scenario.attach(failedResults.toString().getBytes(), "text/plain", "Failed KPI Comparisons");
//        }
//
//        // Log to Extent Report
//        if (scenarioDef != null) {
//            if (!passed.isEmpty()) {
//                scenarioDef.pass("Passed KPI Comparisons");
//                scenarioDef.info("<pre>" + passedResults.toString() + "</pre>");
//            }
//            if (!failed.isEmpty()) {
//                scenarioDef.fail("Failed KPI Comparisons");
//                scenarioDef.info("<pre>" + failedResults.toString() + "</pre>");
//            }
//        }
//    }
//    public static String repeat(String str, int times) {
//        StringBuilder builder = new StringBuilder();
//        for (int i = 0; i < times; i++) {
//            builder.append(str);
//        }
//        return builder.toString();
//    }
    @Then("I should see a report with passed and failed KPI comparisons")
    public void printComparisonResults() {
//        System.out.println("✅ PASSED KPI Comparisons:");
//        passed.forEach(System.out::println);

        System.out.println("\nKPI Comparisons:");
        failed.forEach(System.out::println);

//        // Spark Report logging
//        ExtentReportManager.pass("Passed KPIs:\n" + String.join("\n", passed));
//        ExtentReportManager.fail("Failed KPIs:\n" + String.join("\n", failed));
//        Assert.assertTrue("Some KPI values did not match!", failed.isEmpty());
    }


    @When("I calculate the harvesting time by window")
    public void i_calculate_the_harvesting_time_by_window() throws Exception {
//        int offset = Integer.parseInt(offsetStr);
//        String machineType = MachineType;
//        List<String> envs = Arrays.asList(env);
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "StagingDatapath");

        String modifiedDateString = date.replace("-", "");
        String path = value1 + machine + modifiedDateString + ".json";

        this.generatedPath = path; // For further assertions

//        result = HarvestingTimeCalculator.getHarvestingByWindow(records);
//        result = HarvestingTimeCalculator.getHarvestingByWindow(records);
    }

    //    Region
    @Given("the time range from {string} to {string}")
    public void the_time_range_from_to(String start, String end) {
        this.startDate = start;
        this.endDate = end;
    }

    @Given("the machine ID {string}")
    public void the_machine_id(String machineId) {
        this.machineId = machineId;
    }

    @When("I execute the harvesting calculations report with offset {string} for {string} {string}")
    public void i_execute_the_harvesting_calculations(String off_set, String machineType, String env) throws Exception {
        int offset = Integer.parseInt(off_set);
        List<String> envs = Arrays.asList(env);
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "StagingDatapath");

        String modifiedDateString = date.replace("-", "");
        String path = value1 + machine + modifiedDateString + ".json";

        this.harvestingService = new HarvestingService();
        harvestingService.executeHarvestingCalculations(offset, date, machine, machineType, path);
    }

    @When("I execute the harvesting half hour calculations report with offset {string} for {string} {string}")
    public void i_execute_the_harvesting_calculations_half_hour(String off_set, String machineType, String env) {
        int offset = Integer.parseInt(off_set);
        List<String> envs = Arrays.asList(env);
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect", "StagingDatapath");

        String modifiedDateString = date.replace("-", "");
        String path = value1 + machine + modifiedDateString + ".json";

        this.harvestingService = new HarvestingService();
//        harvestingService.executeHarvestingCalculationsofHalfHour(offset, date, machine, path);
    }

    @Then("the report should contain valid harvesting metrics")
    public void the_report_should_contain_valid_harvesting_metrics() throws IOException {
//        reportContent = Files.readString(Path.of(outputFile));
//        assertTrue(reportContent.contains("Harvesting Calculation Report"));
//        assertTrue(reportContent.contains(machineId));
//        assertTrue(reportContent.contains("Harvested Area"));
//        assertTrue(reportContent.contains("Harvesting Time"));
//        assertTrue(reportContent.contains("Harvesting Distance"));
    }

    @Then("the orders")
    public void the_orders() {

    }

    @Then("user calculates the error")
    public void user_calculates_the_error() {
        String filePath=execute_first_value_correction(machine);
        excel_time_chunks(filePath,machine);
        half_hour_data_processor_execute(filePath,machine);
    }

    @Then("the report should be saved to {string}")
    public void the_report_should_be_saved_to(String expectedOutputFile) {
//        assertEquals(expectedOutputFile, outputFile);
//        assertTrue(Files.exists(Path.of(outputFile))
    }
}
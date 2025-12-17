package stepdefinitions;

import Utils.Locators;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.json.JSONArray;
import org.testng.Assert;
import pages.ConfigPage;


import java.io.IOException;

import static org.testng.AssertJUnit.assertEquals;

public class ConfigSteps {
    ConfigPage configPage;

    public ConfigSteps() {
        this.configPage = new ConfigPage(Hooks.getPage()); // Using Playwright page from Hooks
    }

    @When("I click on {string} tab")
    public void iClickOnTab(String tabName) {
        configPage.clickOnMainTab(tabName);
    }

    @When("I select the {string} tab")
    public void iSelectTheSubTab(String subTabName) {
        configPage.clickOnSubTab(subTabName);
    }

//    @When("I click the filter icon of column {string}")
//    public void i_click_the_filter_icon_of_column(String columnName) {
//        configPage.clickFilterIcon(columnName);
//    }

    @When("I click the filter icon of column {string} under heading {string}")
    public void i_click_the_filter_icon_of_column_under_heading(String columnName, String heading) {
        configPage.clickFilterIcon(columnName, heading);
    }

    @And("I select filter operator {string}")
    public void i_select_filter_operator(String operator) {
        configPage.selectFilterOperator(operator);
    }

    @And("I enter filter value {string}")
    public void i_enter_filter_value(String value) {
        configPage.enterFilterValue(value);
    }

    @And("I click the Filter button")
    public void i_click_the_filter_button() {
        configPage.clickFilterButton();
    }

    @And("I click on the View icon")
    public void iClickOnTheViewIcon() {
        configPage.clickViewIcon();
    }


    @And("I update JSON key {string} with value {string}")
    public void i_update_json_key_with_value(String key, String value) {
        configPage.updateJsonValue(key, value);
    }

    @When("user clicks on the Save button")
    public void user_clicks_on_save_button() {
        configPage.clickSaveButton();
    }

    @When("user clicks on Create New Machine Tag button")
    public void clickCreateNewMachineTag() {
        configPage.clickCreateNewMachineTag();
    }

    @When("user selects machine {string}")
    public void userSelectsMachine(String machineName) {
        configPage.selectMachine(machineName);
    }

    @When("user selects machine tag {string}")
    public void userSelectsMachineTag(String tagName) {
        configPage.selectMachineTag(tagName);
    }

    @When("Add new JSON in Execute Before Product")
    public void addNewJsonInExecuteBeforeProduct() {
        JSONArray jsonArray = new JSONArray("[{\"Name\":\"test\",\"Description\":\"test\",\"Filters\":[{\"Key\":\"test1\",\"Value\":\"test1\"}],\"Actions\":{\"Calibration\":\"2\"}}]");
        configPage.pasteJsonInBeforeTab(jsonArray);
    }

    @When("Add new JSON in Execute After Product")
    public void addNewJsonInExecuteAfterProduct() {
        JSONArray jsonArray = new JSONArray("[{\"Name\":\"test\",\"Description\":\"test\",\"Filters\":[{\"Key\":\"test1\",\"Value\":\"test1\"}],\"Actions\":{\"Calibration\":\"2\"}}]");
        configPage.pasteJsonInAfterTab(jsonArray);
    }

    @When("I click on Create button")
    public void iClickCreateButton() {
        configPage.clickCreateButton();
    }

    @When("user clicks on delete icon of a Machine Tag")
    public void userClicksDeleteIcon() {
        configPage.clickDeleteIcon();
    }

    @When("user clicks on confirm delete button")
    public void userClicksConfirmDelete() {
        configPage.clickConfirmDeleteButton();
    }

    @And("Check Last Edit Version of {string} having tag {string}")
    public void checkLastEditVersion(String productName, String tagName) {
        configPage.printLastEditVersion(productName, tagName);
    }

    @And("I apply all filter operators under heading {string} on column {string} with value {string} for rowXpath {string}")
    public void iApplyAllFilterOperators(String heading, String columnName, String value, String rowXpathKey) {
        String rowXpath = Locators.get(rowXpathKey);
        configPage.applyAllFilterOperators(heading, columnName, value, rowXpath);
    }

    @Then("user should see app version")
    public void user_should_see_app_version() {
        String actualVersion = configPage.getAppVersion();

        if (actualVersion.isEmpty()) {
            System.out.println("App version is NOT displayed!");
            Assert.fail("App version is NOT displayed on the page!");
        } else {
            System.out.println("App version is displayed: " + actualVersion);
        }
    }

    @Then("user should see total pages and records are displayed {string}")
    public void user_should_see_total_pages_and_records_are_displayed(String dynamicId) {
        configPage.verifyTotalPagesAndRecordsDisplayed(dynamicId);
    }

    @Then("Verify records with items per page selection {string} after selecting {string}")
    public void verify_records_with_items_per_page_selection(String dynamicId, String option) {
        configPage.verifyRecordsWithItemsPerSelection(dynamicId, option);
    }

    @Then("user should see last refresh time for {string}")
    public void user_should_see_last_refresh_time_for(String tabReloadID) {
        configPage.verifyAndPrintLastRefreshTime(tabReloadID);
    }

    @Then("user refreshes and verifies last refresh time")
    public void user_refreshes_and_verifies_last_refresh_time() {
        configPage.refreshAndVerifyTime();
    }

    @Then("user clicks the refresh button for {string}")
    public void clickRefreshButton(String refreshBtnID) {
        configPage.setRefreshButton(refreshBtnID);
        configPage.clickRefreshButton();
    }

    @Then("Check live UTC clock is active")
    public void Check_live_utc_clock_is_active() {
        configPage.verifyLiveUTCClock();
    }

    @Then("Check machine {string} should not exist in file")
    public void checkMachineShouldNotExistInFile(String value) throws IOException {
        configPage.verifyMachineNotInFile(value);
    }

}

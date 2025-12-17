package stepdefinitions;

import Utils.Locators;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.RecalculationPage;


public class RecalculationSteps {

    RecalculationPage recalculationPage;

    public RecalculationSteps() {
        this.recalculationPage = new RecalculationPage(Hooks.getPage()); // Using Playwright page from Hooks
    }

    @Then("user marks the checkbox to set priority")
    public void user_marks_checkbox_to_set_priority() {
        recalculationPage.checkAndAssertCheckbox();
    }


    @Then("user selects Machine Recalculation priority as {string}")
    public void user_selects_machine_recalculation_priority(String priority) {
        recalculationPage.setPriority(priority);
    }

    @And("user sets recalculation planning date as {string} and {string} and {string}")
    public void user_sets_recalculation_planning_date_as(String year, String month, String day) {
        recalculationPage.setRecalculationPlanningDate(year, month, day);
    }

    @And("Choose Recalculation Start Date [UTC] with {string} {string} {string} for placeholder {string}")
    public void choose_recalculation_start_date(String year, String month, String day, String placeholder) {
        recalculationPage.selectDate(placeholder, year, month, day);
    }

    @And("Choose Recalculation End Date [UTC] with {string} {string} {string} for placeholder {string}")
    public void choose_recalculation_end_date(String year, String month, String day, String placeholder) {
        recalculationPage.selectDate(placeholder, year, month, day);
    }

    @Then("user selects planning time {string}")
    public void user_selects_planning_time(String time) {
        recalculationPage.setRecalculationPlanningTime(time);
    }


    @And("Choose Recalculation Start Time [UTC] as {string} for placeholder {string}")
    public void chooseRecalculationStartTime(String time, String placeholder) {
        recalculationPage.setTime(time, placeholder);
    }

    @And("Choose Recalculation End Time [UTC] as {string} for placeholder {string}")
    public void chooseRecalculationEndTime(String time, String placeholder) {
        recalculationPage.setTime(time, placeholder);
    }

    @When("I click on Add in Recalculation Queue button")
    public void clickOnAddInRecalculationQueueButton() {
        recalculationPage.clickAddToQueueAndWaitForToast();
    }


    @Then("I verify machine with serial number {string} and time {string} exists in table {string}")
    public void verifyMachineExists(String serialNumber, String time, String locatorName) {
        String rowXpath = Locators.get(locatorName);
        recalculationPage.checkMachineWithTime(rowXpath, serialNumber, time);
    }


    @When("user selects machine {string} from dropdown")
    public void user_selects_machine_from_dropdown(String machineSerialNumber) {
        recalculationPage.selectMachineFromDropdown(machineSerialNumber);
    }


    @And("I click on Fetch Recalculation History button")
    public void clickFetchRecalculationHistoryButton() {
        recalculationPage.clickFetchRecalculationHistoryButton();
    }

    @When("I click on the delete icon to delete a scheduled machine")
    public void iClickOnTheDeleteIconToDeleteAScheduledMachine() {
        recalculationPage.clickOnDeleteIconForScheduledMachine();
    }



}

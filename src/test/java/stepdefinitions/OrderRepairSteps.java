package stepdefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import pages.OrderRepairPage;


public class OrderRepairSteps {

    public OrderRepairPage orderRepairPage;
    public OrderRepairSteps() {
        this.orderRepairPage = new OrderRepairPage(Hooks.getPage());
    }

    @Given("I load machine list from JSON file {string}")
    public void i_load_machine_list_from_json_file(String jsonFileName) {
        orderRepairPage.loadMachineListFromJson(jsonFileName);
    }

    @When("I re-sync orders for each machine from {string} to {string}")
    public void i_resync_orders_for_each_machine(String fromDate, String toDate) {
        orderRepairPage.reSyncMachines(fromDate, toDate);
    }

}

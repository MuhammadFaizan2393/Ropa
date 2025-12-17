package stepdefinitions;


import com.microsoft.playwright.Page;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import java.util.*;
import io.cucumber.java.en.Then;
import pages.*;

public class MachineSelectionSteps {
    MachineSelectionPage machineSelectionPage;
    Page page;

    public MachineSelectionSteps() {
        this.page = Hooks.getPage();
    }


    @Then("user clicks on the {string} button")
    public void user_clicks_on_the_rconnect_button(String string) throws InterruptedException {
        machineSelectionPage.LeftMenuisClicked(string);
    }
    @Then("user is able to see {string} view button")
    public void user_is_able_to_see_view_button(String string) throws InterruptedException {
        machineSelectionPage.ViewBtnisVisible(string);
    }
    @Then("user clicks on the {string} view button")
    public void user_clicks_on_the_view_button(String string) throws InterruptedException {
        machineSelectionPage.ClickViewBtn(string);
    }

    @Then("user verify the myROPA Logo is displayed on Home Page")
    public void user_verify_the_myROPA_Logo_is_displayed() {
        machineSelectionPage = new MachineSelectionPage(page);
        machineSelectionPage.LogoIsDisplayed();
    }

    @Then("user clicks logo so that user lands on the myROPA Home page")
    public void user_clicks_logo_so_that_user_lands_on_the_myROPA_Home_page() {
        machineSelectionPage.LogoIsClicked();
    }
    @Then("user verifies the list view is displayed")
    public void user_verifies_the_list_view_is_displayed() {
        machineSelectionPage.MachineListListView();
    }
    @Then("user verifies the grid view is displayed")
    public void user_verifies_the_grid_view_is_displayed() {
        machineSelectionPage.MachineListGridView();
    }

    @Then("user clicks on first ticket")
    public void user_clicks_on_first_ticket() {
        machineSelectionPage.FirstCardGridView();
    }
    @Then("user verify details page open with same ticket details")
    public void user_verify_details_page_open_with_same_ticket_details() {
        machineSelectionPage.FirstCardGridView();
    }

    @Then("user clicks on the Imprint button to see if the Imprint page gets displayed")
    public void user_clicks_on_the_Imprint_button_to_see_if_the_Imprint_page_gets_displayed() {
        machineSelectionPage.ImprintClick();
    }
    @Then("user clicks on the Imprint button to see if the Privacy Statement page gets displayed")
    public void user_clicks_on_the_Imprint_button_to_see_if_the_Privacy_Statement_page_gets_displayed() {
        machineSelectionPage.PrivacyStatementClick();
    }
    @Then("user clicks on the Imprint button to see if the T&C page gets displayed")
    public void user_clicks_on_the_Imprint_button_to_see_if_the_TandC_page_gets_displayed() {
        machineSelectionPage.TandCClick();
    }

    @Then("user is able to see the footer {string} on the Machine List Page")
    public void user_is_able_to_see_the_footer_on_the_Machine_List_Page(String string) {
        machineSelectionPage.MachineListFooter(string);
    }

    @Then("user verify the in left Menu {string} is displayed")
    public void user_verify_the_left_Menu_is_displayed(String string) {
        machineSelectionPage.LeftisVisible(string);
    }

    @Then("user clicks on Download center from Left menu")
    public void user_clicks_on_Downlaod_center_from_Left_menu() throws InterruptedException {
        machineSelectionPage.DownloadCenterLeftMenuisClicked();
    }

    @Then("user verify the in left Menu {string} is clicked")
    public void user_verify_the_left_Menu_is_clicked(String string) throws InterruptedException {
        machineSelectionPage.LeftMenuisClicked(string);
    }

    @Then("user is able to see Account Screen")
    public void user_is_able_to_see_account_screen() {

    }

    @Then("user Selects Customer")
    public void user_selects_customer() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user clicks {string} button")
    public void user_clicks_button(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user clicks on the icon select")
    public void user_clicks_on_the_icon_select() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user is able to see the dropdown")
    public void user_is_able_to_see_the_dropdown() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user is able to select {string} from dropdown")
    public void user_is_able_to_select_from_dropdown(String string) {
        page.locator("label").filter(new Locator.FilterOptions().setHasText(string)).click();
    }

    @Then("user clicks Save button")
    public void user_clicks_save_button() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user can see the alert {string}")
    public void user_can_see_the_alert(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("user clicks on the up arrow")
    public void user_clicks_on_the_up_arrow() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }



    @Then("user verify the {string}")
    public void user_verify_the(String value) throws Exception {
        machineSelectionPage.VerifyLocator(value);
    }

    @Then("user verify the R Connect option is displayed")
    public void user_verify_the_R_Connect_option_is_displayed() {
        machineSelectionPage.VerifyTheRconnectOptionDisplayed();
    }

    @Then("user verify the {string} is clicked")
    public void user_verify_the_profileimg_is_clicked(String value) throws Exception {
        machineSelectionPage.ProfilemyROPAisClicked(value);
    }

    @Then("user verify the {string} is displayed on Home")
    public void user_verify_the_profile_img_is_displayed_on_Home(String string) throws Exception {
        machineSelectionPage.ProfilemyROPAisDisplayed(string);
    }

    @Then("user verifies the {string} text displayed")
    public void user_verify_the_text_is_displayed(String value) {
        machineSelectionPage.VerifyTextDisplayed(value);
    }

    @Then("user clicks on {string} bar")
    public void user_clicks_on_the_Search_bar(String string) {
        machineSelectionPage.SearchisVisible(string);
    }

    @Then("user fills {string} in {string} bar")
    public void user_fills_Data_in_bar(String string, String string1) {
        machineSelectionPage.FillDataInSearchBar(string, string1);
    }

    @Then("user selects {string} as company")
    public void user_selects_company(String string) {
        machineSelectionPage.SelectROPAAsCompany(string);
    }

    @Then("user verify the load spinner is displayed")
    public void user_verify_the_load_spinner_is_displayed() {
        machineSelectionPage.SpinnerisVisible();
    }

    @Then("user verify the img is displayed with Ropa")
    public void user_verify_the_img_is_displayed_with_Ropa() {
        machineSelectionPage.ImgisVisible();
    }

    @Then("user verify the {string} text is clicked")
    public void user_verify_the_text_is_clicked(String value) throws Exception {
        machineSelectionPage.ClickTextDisplayed(value);
    }

    @Then("user gets data from table from postgreSQL")
    public void user_gets_data_from_table_from_postgre_sql() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("user verifies the number of count is of Machine")
    public void user_verifies_the_number_of_count_is_of_machine() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }


    @Then("user clicks the {string}")
    public void user_clicks_the(String value) throws Exception {
        machineSelectionPage.ClickLocator(value);
    }


    //Steps written but never used
    @Then("user verify the {string} as title")
    public void user_verify_the_string_is_displayed() {
        machineSelectionPage.TitleText();
    }

    @Then("user verify the three dot drop down is displayed")
    public void user_verify_the_three_dot_drop_down_is_displayed() {
        machineSelectionPage.LogoIsDisplayed();
    }

    @Then("user verifies the page {string} contains text {string}")
    public void user_verifies_the_text_is_displayed(String value, String value1) {
        machineSelectionPage.VerifyTextContainsDisplayed(value, value1);
    }

    @Then("user verify the pop up {string} is displayed")
    public void user_verify_the_pop_up_is_displayed(String string) {
        machineSelectionPage.ClearisVisible(string);
    }

    @Then("Click on any machine available on dashboard page")
    public void click_on_any_machine_available_on_dashboard_page() {
        // Write code here that turns the phrase above into concrete actionsthrow new io.cucumber.java.PendingException();a
}
    @Then("See the map available on single view page")
    public void see_the_map_available_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("See the auto zoom icon in map")
    public void see_the_auto_zoom_icon_in_map() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("Zoom in the map by clicking on zoom-in icon")
    public void zoom_in_the_map_by_clicking_on_zoom_in_icon() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
    @Then("Verify that auto zoom icon is clickable in map on single view page")
    public void verify_that_auto_zoom_icon_is_clickable_in_map_on_single_view_page() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }
//    @Then("user verify the production scenario")
//    public void user_verify_the_production_scenario() {
////        machineSelectionPage = new MachineSelectionPage(page);
//        machineSelectionPage.DailyMethod();
//    }


}

package stepdefinitions;

import io.cucumber.java.en.Then;

import com.microsoft.playwright.*;
import org.junit.Assert;
import pages.*;

import java.io.IOException;

public class DownloadCenterSteps extends BasePage {
    MachineSelectionPage machineSelectionPage;
    DownloadCenterPage downloadCenterPage;

    Page page;

    public DownloadCenterSteps() {

        this.page = Hooks.getPage();
    }

    @Then("user lands on Download Center page")
    public void user_lands_on_Download_Center_page() throws InterruptedException {
        downloadCenterPage = new DownloadCenterPage(page);
        downloadCenterPage.IsVisible();
    }

    @Then("user verify the Search bar is displayed")
    public void user_verify_the_Search_bar_is_present() {
        downloadCenterPage.VerifySearchBar();
    }
    @Then("user clicks on Search bar")
    public void user_clicks_on_Search_bar() {
        downloadCenterPage.clickSearchBar();
    }

    @Then("user verify the {string} is displayed")
    public void user_verify_the_profileimg_is_displayed(String value) throws Exception {
        downloadCenterPage.ElementisDIsplayed(value);
    }

    @Then("user selects the language as {string}")
    public void user_selects_the_language_as_language(String value) throws Exception {
        downloadCenterPage.ElementisSelectedFromDDL(value);
    }

    @Then("user Verify the toggle language dropdown is visible and clickable")
    public void user_Verify_the_toggle_language_dropdown_is_visible_Clickable() throws InterruptedException {
        downloadCenterPage.DownloadCenterDropDownIsVisible();
    }

    @Then("user Verify the toggle language dropdown is clicked")
    public void user_Verify_the_toggle_language_dropdown_is_Clicked() throws InterruptedException {
        downloadCenterPage.DownloadCenterDropDownIsClicked();
    }
//    @Then("user reads the data from the {string}")
//    public void user_Verify_the_toggle_language_dropdown_is_Clicked() throws InterruptedException {
//        downloadCenterPage.DownloadCenterDropDownIsClicked();
//    }

    @Then("user Verify the {string} is displayed")
    public void user_Verify_the_text_is_displayed(String string) {
        downloadCenterPage.VerifyTextDisplayed(string);
    }

    @Then("user Verify the {string} is displayed as companyname")
    public void user_Verify_the_text_is_displayed_as_companyName(String string) {
        downloadCenterPage.VerifyROPADisplayed(string);
    }

    @Then("user clicks on the first document")
    public void user_clicks_on_the_first_document() throws Exception {
        downloadCenterPage.ClickFirstDocument();
    }

    @Then("user can see the total num of documents displayed are {string} on {string} Screen")
    public void user_can_see_the_total_num_of_documents_displayed_are(String string, String propertyfileName) throws Exception {
        downloadCenterPage.GetALLElements(string, propertyfileName);
    }
    @Then("assert user is able to see the Preview document button")
    public void user_is_able_to_see_the_Preview_document_button() throws Exception {
        downloadCenterPage.PreviewDocumentBtnVisible();
    }  @Then("assert user is able to see the Download document button")
    public void user_is_able_to_see_the_Download_document_button() throws Exception {
        downloadCenterPage.DownloadDocumentBtnVisible();
    }
    @Then("user verify the document is of PDF type")
    public void user_verify_the_document_is_of_PDF_type() throws Exception {
        downloadCenterPage.documentType();
    }
    @Then("user clicks on the grid view")
    public void user_clicks_on_the_Grid_view() throws Exception {
        downloadCenterPage.ClickTheGridViewBtn();
    }
    @Then("user clicks on the List view")
    public void user_clicks_on_the_List_view() throws Exception {
        downloadCenterPage.ClickTheListViewBtn();
    }
    @Then("user verfiy the document count total pages {string}")
    public void user_verfiy_the_document_count_on_current_page(String string) throws Exception {
        downloadCenterPage.rowCount(string);
    }
    @Then("user goes to the next page")
    public void user_goes_to_the_next_page() throws Exception {
        downloadCenterPage.NextPageButton();
    }
    //    @Then("user verify type column")
//    public void user_verify_type_column() throws Exception {
//        downloadCenterPage.typeColumn();
////        Assert.assertTrue((page.getByText(string)).isVisible());
//    }
    @Then("user verify {string} column")
    public void user_verify_table_column(String string) throws Exception {
        downloadCenterPage.tableColumn(string);
//        Assert.assertTrue((page.getByText(string)).isVisible());
    }
    @Then("user clears the Product filter")
    public void user_clears_the_Product_filter() throws Exception {
        downloadCenterPage.ClickClearProductFilter();
    }
    @Then("user clears the Document type filter")
    public void user_clears_the_DocumentType_filter() throws Exception {
        downloadCenterPage.ClickClearDocumentFilter();
    }
//    @Then("user picks the titles for every document on grid view")
//    public void user_picks_the_titles_for_every_document_on_grid_view() throws Exception {
//        downloadCenterPage.PickTitle();
//    }

    @Then("user verify the end of the page is displayed")
    public void user_verify_the_end_of_the_page_is_displayed() {
        downloadCenterPage.EndOfPage();
    }
    @Then("user should not be able to scroll down")
    public void user_should_not_be_able_to_scroll_down() {
        downloadCenterPage.CanNotScroll();
    }
    @Then("user picks the {string} for every document on grid view")
    public void user_picks_the_title_for_every_document_on_grid_view(String string) throws IOException {
        downloadCenterPage.PickTheDocumentTitleForGridView(string);
    }
    @Then("user picks the {string} for every document")
    public void user_picks_the_for_every_document(String string) throws Exception {
        downloadCenterPage.PickTitle(string);
    }
    @Then("user is able to connect the postgre SQL")
    public void user_is_able_to_connect_the_postgre_sql() {
        downloadCenterPage.createPostgreConnection();
    }
    @Then("user gets data from {string} table from postgreSQL")
    public void user_get_the_titles_from_the_documents_table_from_postgre_sql(String string) {
        downloadCenterPage.queryDatabase(string);
    }
    @Then("comparing the documents titles from {string} to {string}")
    public void comparing_the_documents_titles_from_myropa_to_postgre(String str1,String str2) {
        downloadCenterPage.compareDocumentTile(str1,str2);
    }

    @Then("user scroll down untill bottom of the page reached")
    public void user_scroll_down_untill_bottom_of_the_page_reached() throws Exception {
        downloadCenterPage.ScrollToBottom();
    }

    @Then("user reads the {string} file and search in List view")
    public void user_picks_the_difference_file(String str) {
        downloadCenterPage.readDifferenceFile(str);
    }

    @Then("user verifies the search bar is getting displayed")
    public void user_verifies_the_search_bar_is_getting_displayed() {

    }
    @Then("user search for each document title in Listview")
    public void user_search_for_each_document_title_in_listview() {

    }

}

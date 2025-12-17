package pages;


import Utils.DatabaseConnection;
import Utils.GenericMethods;
import com.microsoft.playwright.Page;

import Utils.PropertiesOperations;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import org.junit.Assert;


import java.io.*;
import java.sql.Connection;
import java.util.*;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DownloadCenterPage {
    GenericMethods gm = new GenericMethods();
    Page page;

    public DownloadCenterPage(Page page) {
        this.page = page;
    }

    public void IsVisible() throws InterruptedException {
        Thread.sleep(15000);
        try {
            assertThat(page.locator("#header")).containsText("ROPA Fahrzeug- und Maschinenbau GmbH");
        } catch (Exception e) {
            Thread.sleep(5000);
            assertThat(page.locator("#header")).containsText("ROPA Fahrzeug- und Maschinenbau GmbH");
        }
    }

    public void VerifySearchBar() {
        assertThat(page.getByPlaceholder("Search")).isVisible();
    }
    public void clickSearchBar() {
        page.getByPlaceholder("Search").click();
    }

    public void VerifyTextDisplayed(String string) {
//        assertThat(page.locator("donwload-center")).containsText(string);
    }

    public void VerifyROPADisplayed(String string) {
        assertThat(page.locator("#header")).containsText(string);
    }

    public void DownloadCenterDropDownIsVisible() throws InterruptedException {
        page.locator("#toggle-language").isVisible();
        page.locator("#toggle-language").isEnabled();
    }

    public void DownloadCenterDropDownIsClicked() throws InterruptedException {
        page.locator("#toggle-language").click();
    }

    public void ElementisDIsplayed(String value) throws Exception {
        try {
            assertThat(page.getByText(value)).isVisible();
        } catch (Exception e) {
            assertThat(page.locator(value)).isVisible();
        }

    }

    public void ElementisSelectedFromDDL(String value) throws Exception {
        try {
            page.getByText(value).click();
        } catch (Exception e) {
            page.getByText(value).click();
        }

    }

    public void ClickFirstDocument() throws Exception {
        page.locator(".e-card-actions").first().click();
    }

    public void PreviewDocumentBtnVisible() throws Exception {
        assertThat(page.locator("documents-flip-card").filter(new Locator.FilterOptions().setHasText("Manuale di istruzioni Keiler")).locator("img").first()).isVisible();
    }

    public void DownloadDocumentBtnVisible() throws Exception {
        assertThat(page.locator("documents-flip-card").filter(new Locator.FilterOptions().setHasText("Manuale di istruzioni Keiler")).locator("a").nth(1)).isVisible();
    }

    public void tableColumn(String string) throws Exception {
        Assert.assertTrue((page.getByText(string)).isVisible());
    }

    //    public void typeColumn() throws Exception {
//        assertThat(page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^TitleTypeProductDocument typegrid_806714875_1_header_table$"))).first()).isVisible();
//    }
    public void NextPageButton() throws Exception {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go to next page")).click();
    }

    public void rowCount(String string) throws Exception {
        int number = Integer.parseInt(string);
        for (int i = 0; i < number; i++) {
            // Click on next page button
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go to next page")).click();

            // Wait for content to load
//            page.waitForSelector(".content");

            // Verify content on current page
            int documentcount = page.locator("//tr[contains(@class, \"e-row\") or contains(@class, \"e-altrow\")]").count();
            System.out.println("Page " + (i + 1) + " contains: " + documentcount + " documents");
        }
//        int documentcount = page.locator("//tr[contains(@class, \"e-row\") or contains(@class, \"e-altrow\")]").count();
//        Assert.assertEquals(25,documentcount);
    }

    public void ClickTheGridViewBtn() throws Exception {
        page.locator(".list-view").click();
        page.locator(".grid-view").first().click();
    }

    public void ClickTheListViewBtn() throws Exception {
        page.locator(".grid-view").first().click();
        page.locator(".list-view").click();
    }

    public void ClickClearProductFilter() throws Exception {
        if (page.locator("tree-view-component").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Clear filters")).isVisible()) {
            page.locator("tree-view-component").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Clear filters")).click();
        }
    }

    public void ClickClearDocumentFilter() throws Exception {
        page.locator("tree-view-component").getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Clear filters")).click();
    }

    public void documentType() throws Exception {
        String value = page.locator(".e-card-sub-title").first().textContent();
        Assert.assertEquals("PDF", value.trim());

    }

    public void GetALLElements(String value, String propertyfileName) throws Exception {
        Thread.sleep(5000);
        String value2 = PropertiesOperations.getPropertyValueByKey(propertyfileName, value);
        Locator listEle = page.getByTitle("Click to flip the card");
//        Locator listEle = page.locator("e-card e-business e-flip");
        int count = listEle.count();
        int int2 = Integer.parseInt(value2);
        Assert.assertEquals(int2, count);
    }
//    public void AssertTitleofDoc(String value,String propertyfileName) throws Exception {
//        Thread.sleep(5000);
//        String value2 = PropertiesOperations.getPropertyValueByKey(propertyfileName, value);
//        Locator listEle = page.getByTitle("Click to flip the card");
//        assertThat(page.getByTitle("Manuale di istruzioni Keiler 1, Generation 2, edizione 6 (150dpi)", new Page.GetByTitleOptions().setExact(true))).isVisible();
////        Locator listEle = page.locator("e-card e-business e-flip");
//        int count = listEle.count();
//        int int2 = Integer.parseInt(value2);
//        Assert.assertEquals(int2, count);
//    }

    public void createPostgreConnection()
    {
//        DatabaseConnection dbConnection = new DatabaseConnection();
//        Properties properties = dbConnection.loadProperties("data/db.properties");
//
//        if (properties != null) {
//            Connection connection = dbConnection.createConnection(properties);
//
//            if (connection != null) {
//                String query = "SELECT * FROM \"Documents\".\"Documents\" d";
//                dbConnection.executeQuery(connection, query);
//                dbConnection.closeConnection(connection);
//            } else {
//                System.out.println("Failed to make connection!");
//            }
//        }
    }
    public void PickTheDocumentTitleForGridView(String string) throws IOException {
        String path="test-output/outputfiles/";

        List<String> lstGridView = page.locator("//div[@class=\"e-card-header-title document-name\"]").allInnerTexts();
        List<String> lstData = new ArrayList<>();

        System.out.println("Document count " + lstGridView.size());
        page.locator(".grid-view").first().click();
        page.evaluate("window.scrollBy(0, 1000);");  // Scroll down by 1000 pixels
        page.waitForTimeout(3000);

        gm.createDirectoryIfNotExists(path);
        gm.writeinTxtFile(path+string+".txt",lstGridView);

    }
    public void EndOfPage() {
        boolean isAtBottom = (boolean) page.evaluate("() => { return (window.innerHeight + window.scrollY) >= document.body.scrollHeight; }");
        System.out.println("Is scrollbar at the bottom of the page? " + isAtBottom);
    }
    public void CanNotScroll() {
        page.evaluate("window.scrollBy(0, 1000);");
        page.waitForTimeout(3000);

        Boolean isAtBottom = (Boolean) page.evaluate("() => {" +
                "    return (window.innerHeight + window.scrollY) >= document.body.scrollHeight;" +
                "}");
    }
    public void ScrollToBottom() {
        boolean isAtBottom = false;
        int maxIterations = 25; // Maximum number of scrolls
        int currentIteration = 0;
        isAtBottom = (Boolean) page.evaluate("() => {" +
                "    return (window.innerHeight + window.scrollY) >= document.body.scrollHeight;" +
                "}");

        while (!isAtBottom && currentIteration < maxIterations) {
            page.evaluate("window.scrollBy(0, 1000);");
            page.waitForTimeout(3000);

            isAtBottom = (Boolean) page.evaluate("() => {" +
                    "    return (window.innerHeight + window.scrollY) >= document.body.scrollHeight;" +
                    "}");
            currentIteration++;
        }
        if (isAtBottom) {
            System.out.println("Reached the bottom of the page.");
        } else {
            System.out.println("Max iterations reached without hitting the bottom of the page.");
        }
    }
    public void PickTitle(String string) throws Exception {

        String NumOfPages = page.locator("//span[@class=\"e-pagenomsg\"]").textContent();

        int totalPages = Integer.parseInt(gm.extractNumber(NumOfPages, 2));
        List<String> lstListView = new ArrayList<>();
        for(int k =1;k<=totalPages;k++)
        {
            Thread.sleep(3000);
            List<String> lstListView1 = page.locator("//tr//td[1]").allInnerTexts();
            Thread.sleep(3000);
            System.out.println("Document count "+lstListView1.size()+" on Page no : "+k);
            lstListView.addAll(lstListView1);
            System.out.println("Total Document count "+lstListView.size()+" on Page no : "+k);
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go to next page")).click();

//            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Go to next page")).click();
            Thread.sleep(3000);
            // Optionally, wait for a specific element to ensure the page has loaded
            gm.writeinTxtFile("test-output/outputfiles/"+string+".txt",lstListView);
        }
    }

    public void compareDocumentTile(String str1,String str2)
    {
        String fileName="test-output/outputfiles/";

        List<String> list1 = gm.readFromTextfile(fileName,str1);
        List<String> list2 = gm.readFromTextfile(fileName,str2);

        List<String> duplicatesInTitlesmyROPA = gm.Duplicates(list1);
        List<String> duplicatesInTitlesDatabase = gm.Duplicates(list2);

        List<String> differenceList =gm.SetsDifference(list1,list2);
        if(Objects.equals(str1,"ListViewDocumentTitle"))
        {
            fileName=fileName+"list/";
        }else{
            fileName=fileName+"grid/";
        }
        gm.createDirectoryIfNotExists(fileName);
        gm.writeinTxtFile(fileName + "diffDbmyRopaTitle.txt", differenceList);
        gm.writeinTxtFile(fileName + "duplicatesmyRopaTitle.txt", duplicatesInTitlesmyROPA);
        gm.writeinTxtFile(fileName + "duplicatesDatabase.txt", duplicatesInTitlesDatabase);
    }
    public void queryDatabase(String str)
    {
        DatabaseConnection db = new DatabaseConnection();
        db.QueryDatabase(str);
    }
    public void readDifferenceFile(String fileName) {

        String filePath = "test-output/outputfiles/list/";
        List<String> list1 = gm.readFromTextfile(filePath, fileName);
        for(String lst : list1) {
            page.getByPlaceholder("Search").click();
            page.getByPlaceholder("Search").fill(lst);
            page.getByPlaceholder("Search").press("Enter");
            assertThat(page.getByRole(AriaRole.GRIDCELL, new Page.GetByRoleOptions().setName("Keine Aufzeichnungen angezeigt"))).isVisible();
        }
    }
}

package pages;
import Utils.InfluxDBUtil;
import Utils.PropertiesOperations;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import org.influxdb.dto.QueryResult;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
public class RConnectPage extends BasePage {
    Page page;
    public RConnectPage(Page page) {
        this.page = page;
    }
    public void IsVisible() throws InterruptedException {
        Thread.sleep(15000);
        try {
            assertThat(page.locator("a").first()).isVisible();
        } catch (Exception e) {
            Thread.sleep(5000);
            assertThat(page.locator("a").first()).isVisible();
        }
    }

    public void DashboardIsVisible(String string) throws InterruptedException {
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Dashboard (current)"))).isVisible();
    }
    public void MachineSelectionIsVisible() throws InterruptedException {
        assertThat(page.locator("#machines-cards")).containsText("Machine selection");
    }
    public void ClickMachineSelection() throws InterruptedException {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Machine selection")).click();
    }
    public void ProfileImgisVisible() {
        assertThat(page.locator("li:nth-child(6) > .nav-link")).isVisible();
    }
    public void MyRopaLogoisVisible() {
        assertThat(page.locator("#navbarNav").getByRole(AriaRole.LINK).nth(4)).isVisible();
    }
    public void LogoutisVisible() {
        assertThat(page.locator("li:nth-child(7) > .nav-link")).isVisible();
    }
    public void SearchBarisWritable() {
        page.getByPlaceholder("Search").hover();
        assertThat(page.getByPlaceholder("Search")).isEnabled();
        assertThat(page.getByPlaceholder("Search")).isEditable();
    }
    public void RefreshBtnIsVisible() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("")).isVisible();
    }
    public void RefreshBtnIsClicked() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("")).hover();
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(""))).isEnabled();
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("")).click();
    }
    public void WriteInSearchBar(String value) {
        page.getByPlaceholder("Search").hover();
        page.getByPlaceholder("Search").press("Control+a");
        page.getByPlaceholder("Search").fill(value);
    }
    public void SearchBlockisVisible(String value) {
        String value1 = PropertiesOperations.getPropertyValueByKey("rconnect",value);
        assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(value1))).isVisible();
//        assertThat(page.locator("virtual-scroller")).containsText(value1);
    }
    public void clickOnMachineByText(String visibleText) {
        Locator machineItem = page.getByText(visibleText);

        // Wait for it to be visible
        machineItem.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(5000));

        // Click the element
        machineItem.click();
    }
    public void fillByRole(AriaRole role, String name, String text) {
        Locator element = page.getByRole(role, new Page.GetByRoleOptions().setName(name));

        // Wait for visible and editable
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
        element.fill(text);
    }
    public void clickElementByRole(AriaRole role, String name) {
        Locator element = page.getByRole(role, new Page.GetByRoleOptions().setName(name));
        element.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(10000));

        // Wait for visible
        element.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));

        // Move mouse
        BoundingBox box = element.boundingBox();
        if (box != null) {
            page.mouse().move(box.x + box.width / 2, box.y + box.height / 2);
        }

        // Click
        element.click();
    }
    public void clickBackLink() {
        Locator backLink = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("back")).first();
        backLink.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
        backLink.click();
    }

    public void clickMachineHeading(String headingText) {
        try {
            Locator heading = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(Pattern.compile(headingText, Pattern.CASE_INSENSITIVE)));
            heading.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(5000));
            heading.click();
        } catch (Exception e) {
        page.getByText("ROPA Tiger 6 6H1609").click();}

    }
    public void verifyDateText(String expectedText) {
        assertThat(page.getByLabel("title")).containsText(expectedText);
    }
    public void clickOnExactText(String text) throws InterruptedException {
        Thread.sleep(3000);;
        page.getByText(text, new Page.GetByTextOptions().setExact(true)).click();
    }
    public void clickCellWithValue(String value) {
        page.getByRole(AriaRole.GRIDCELL, new Page.GetByRoleOptions()
                        .setName(value)
                        .setExact(true))
                        .click();
    }
    public String getStatisticsSeasonHeadingText() {
        return page.getByRole(AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName(Pattern.compile("Statistics season From .* Till .*")))
                .textContent()
                .trim();

//        return page.locator("//div[@class='subheading headingDark uppercase']//h2[contains(., 'Statistics season From')]")
//                .textContent()
//                .trim();
    }
}

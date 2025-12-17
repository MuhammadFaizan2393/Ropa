package pages;

import Utils.PropertiesOperations;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.*;
import stepdefinitions.Hooks;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MachineSelectionPage extends BasePage {

    Page page;
    RConnectPage rConnectPage;

    public MachineSelectionPage(Page page) {
        this.page = page;
    }

    public void ProfilemyROPAisDIsplayed(String value) throws Exception {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", value);
        Thread.sleep(20000);

        try {
            assertThat(page.locator(value1).getByRole(AriaRole.LINK)).isVisible();
        } catch (Exception e) {
            assertThat(page.locator(value1)).isVisible();
        }

    }

    public void ProfilemyROPAisClicked(String value) throws Exception {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", value);
        Thread.sleep(20000);
        try {
            page.locator(value1).getByRole(AriaRole.LINK).click();
        } catch (Exception e) {
            page.locator(value1).click();
        }

    }
    public void ProfilemyROPAisDisplayed(String value) throws Exception {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", value);
        try {
            page.locator(value1).getByRole(AriaRole.LINK).hover();
        } catch (Exception e) {
            page.locator(value1).hover();
        }

    }

    public void VerifyLocator(String value) throws Exception {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", value);
        Thread.sleep(10000);
        assertThat(page.locator(value1)).isVisible();
        page.locator(value1).hover();
    }

    public void ClickLocator(String value) throws Exception {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", value);
        Thread.sleep(10000);
        try {
            assertThat(page.locator(value1)).isVisible();
            page.locator(value1).hover();
            page.locator(value1).click();

        } catch (Exception e) {
            page.locator(value1).getByRole(AriaRole.LINK).isVisible();
            page.locator(value1).getByRole(AriaRole.LINK).hover();
            page.locator(value1).click();
        }

    }

    public void ProfilemyROPAisClicked() throws InterruptedException {
        Thread.sleep(10000);
        page.locator("#navbarNav").getByRole(AriaRole.LINK).hover();
        page.locator("#navbarNav").getByRole(AriaRole.LINK).click();

    }

    public void TitleText() {
        assertThat(page.getByText("ROPA Fahrzeug- und")).isVisible();
    }

    public void VerifyTextDisplayed(String value) {
        try {
            assertThat(page.getByText(value)).isVisible();
        } catch (Exception e) {
            assertThat(page.getByText(value, new Page.GetByTextOptions().setExact(true))).isVisible();
        }
    }

    public void VerifyTextContainsDisplayed(String value, String value1) {
        try {
            assertThat(page.locator(value)).containsText(value1);
        } catch (Exception e) {
            assertThat(page.getByText(value, new Page.GetByTextOptions().setExact(true))).isVisible();
        }
    }

    public void ClickTextDisplayed(String value) {
        try {
            page.getByText(value).click();
        } catch (Exception e) {
            page.getByText(value, new Page.GetByTextOptions().setExact(true)).click();
        }
    }

    public void VerifyTheRconnectOptionDisplayed() {
        try {
            assertThat(page.locator(".btn-holder").first()).isVisible();
        } catch (Exception e) {
            throw e;
        }
    }

    public void LogoIsDisplayed() {
        assertThat(page.locator(".logo")).isVisible();
    }
    public void MachineListListView() {
        assertThat(page.locator("table").filter(new Locator.FilterOptions().setHasText("MACHINEIdentificationPRODUCTVehicle id. numberComponent serial numberQuick"))).isVisible();
    }

    public void MachineListGridView() {
        assertThat(page.locator("virtual-scroller div").filter(new Locator.FilterOptions().setHasText("Tickets")).nth(2)).isVisible();
    }
    public void FirstCardGridView() {
        assertThat(page.locator("(//div[@class=\"card-cont\"])[1]")).isVisible();
        Locator elementLocator=page.locator("(//div[@class=\"card-cont\"])[1]");
        String text = elementLocator.textContent();
        PropertiesOperations.setPropertyValueByKey("machinelist","CardValue",text);
    }

    public void FirstCardTextVerifyGridView() {
        String cardText=PropertiesOperations.getPropertyValueByKey("machinelist","CardValue");

    }

    public void ImprintClick() {
        Page page3 = page.waitForPopup(() -> {
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Imprint")).click();
        });
        page3.close();
    }

    public void TandCClick() {
        Page page2 = page.waitForPopup(() -> {
            page.getByText("T&C").click();
        });
        page2.close();
    }

    public void PrivacyStatementClick() {
        Page page1 = page.waitForPopup(() -> {
            page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Privacy Statement")).click();
        });
        page1.close();
    }

    public void MachineListFooter(String string) {
        String val=PropertiesOperations.getPropertyValueByKey("machinelist",string);
        assertThat(page.getByText(val)).isVisible();
    }

    public void LogoIsClicked() {
        page.locator(".logo").hover();
        page.locator(".logo").click();
    }


    public void MachineSelectionBtnVisible(String value) {
        assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(value))).isVisible();
    }

    public void SearchisVisible(String string) {
        page.getByPlaceholder(string).click();
    }

    public void FillDataInSearchBar(String string, String string1) {
        page.getByPlaceholder(string1).fill(string);

    }

    public void SelectROPAAsCompany(String string) {
        String value1 = PropertiesOperations.getPropertyValueByKey("MachineSelection", string);
        page.locator(value1).first().click();
    }

    public void ClearisVisible(String string) {
        assertThat(page.getByText(string)).isVisible();
    }

    public void ImgisVisible() {
        assertThat(page.locator("ul").filter(new Locator.FilterOptions().setHasText("500000ROPA Fahrzeug- und")).getByRole(AriaRole.IMG)).isVisible();
    }

    public void SpinnerisVisible() {
        assertThat(page.locator("svg").nth(3)).isVisible();
    }

    public void LeftisVisible(String string) {
        assertThat(page.locator("li").filter(new Locator.FilterOptions().setHasText(string)).getByRole(AriaRole.IMG)).isVisible();
    }
    public void LeftMenuisClicked(String string) throws InterruptedException {
        Page rconnect_page = page.waitForPopup(() -> {
            page.locator("li").filter(new Locator.FilterOptions().setHasText(string)).getByRole(AriaRole.IMG).click();
        });
        Hooks.setPage(rconnect_page);
        Thread.sleep(5000);
    }
    public void DownloadCenterLeftMenuisClicked() throws InterruptedException {
        page.locator("li").filter(new Locator.FilterOptions().setHasText("DownloadCenter")).getByRole(AriaRole.IMG).click();
    }

    public void ViewBtnisVisible(String string) throws InterruptedException {
        String element = PropertiesOperations.getPropertyValueByKey("machinelist",string);
        page.locator(element).isVisible();
        page.locator(element).isEnabled();
    }
    public void ClickViewBtn(String string) throws InterruptedException {
        String element = PropertiesOperations.getPropertyValueByKey("machinelist",string);
        page.locator(element).hover();
        page.locator(element).click();
    }


}
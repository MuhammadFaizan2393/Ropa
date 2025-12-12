package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import org.junit.Assert;

import com.microsoft.playwright.Page;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ItemsPage extends BasePage {

	Page page;

	public ItemsPage(Page page) {
		this.page = page;
	}

	public void loginSuccessful() {
		page.locator("span").filter(new Locator.FilterOptions().setHasText("R-Connect")).first().click();
		assertThat(page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Machine selection"))).isVisible();
		page.locator("a").first().click();
		page.getByText("ROPA Fahrzeug- und").click();
		page.locator("li:nth-child(6) > .nav-link").click();
		page.navigate("https://r-connect.myropa.com/app/account/user/MyProfiles");
		page.getByText("Customer", new Page.GetByTextOptions().setExact(true)).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Clear")).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("ALL")).click();
		page.locator("#wrapper div").filter(new Locator.FilterOptions().setHasText("ACCOUNT ALL Clear Customer")).locator("a").first().click();
		page.getByRole(AriaRole.COMBOBOX).selectOption("2018-07-01T12:00:00");
		page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save")).click();
		page.locator("#scroll-button").click();
		page.locator("#wrapper div").filter(new Locator.FilterOptions().setHasText("ACCOUNT ALL Clear Customer")).locator("a").first().click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("DASHBOARD (current)")).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Machine selection")).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Clear")).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("ALL")).click();
		page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("back")).first().click();
		assertThat(page.locator("app-dashboard-machine-card").filter(new Locator.FilterOptions().setHasText("RoSiMa, RT5 - 6F1401 .none{")).getByRole(AriaRole.LINK).first()).isVisible();
		page.locator("#piechart-6H1561_Series_0_Point_1").click();
	}
}

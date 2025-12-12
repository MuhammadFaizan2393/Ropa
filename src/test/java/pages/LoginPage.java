package pages;

import Utils.PropertiesOperations;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.options.AriaRole;
//import io.cucumber.messages.Messages;
import org.junit.Assert;
import com.microsoft.playwright.*;
import com.microsoft.playwright.Page;
import stepdefinitions.Hooks;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginPage {
	
	Page page;
	BrowserContext context;

	  public LoginPage(Page page) { 
		  this.page = page;
		  this.context = page.context();
     }


	public void login(String username1,String password1) throws Exception {
		  Thread.sleep(1000);
		String username = PropertiesOperations.getPropertyValueByKey(username1);
		String password = PropertiesOperations.getPropertyValueByKey(password1);

		page.getByPlaceholder("User name").hover();
		page.getByPlaceholder("User name").click();
		page.getByPlaceholder("User name").fill(username);
		page.getByPlaceholder("*************").hover();
		page.getByPlaceholder("*************").click();
		page.getByPlaceholder("*************").fill(password);
	}
	
	public void loginFailed() {
		boolean visible = page.isVisible("//h3[text()='Epic sadface: Sorry, this user has been locked out.']");
		Assert.assertTrue(visible);
	}

	public void loginSuccessful() {
		try{
			Thread.sleep(30000);
			assertThat(page.locator("#navbarNav").getByRole(AriaRole.LINK)).isVisible();
			assertThat(page.getByText("ROPA Fahrzeug- und")).isVisible();
		}catch (Exception e) {
			System.out.println(e);
		}

	}
	public void loginUnSuccessful(String string) {
		try{
			assertThat(page.getByRole(AriaRole.LISTITEM)).containsText(string);
		}catch (Exception e) {
			System.out.println("Invalid username and password not - getting displayed after invalid credentials - Error:"+e);
		}

	}
	public void UsernameisVisibleandEditable() {
		try{
			assertThat(page.locator("Username")).isVisible();
			assertThat(page.getByPlaceholder("Username")).isEditable();
		}catch (Exception e) {
			System.out.println(e);
		}

	}
	public void PasswordisEditable() {
		try{
			assertThat(page.getByPlaceholder("*************")).isVisible();
			assertThat(page.getByPlaceholder("*************")).isEditable();
		}catch (Exception e) {
			System.out.println(e);
		}

	}
	public void LoginisClickable() {
		assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log in"))).isVisible();
		assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log in"))).isEnabled();
	}

	public void ClicksLoginBtn() {
		  try {
			  page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log in")).hover();
			  page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log in")).click();
			  this.context = Hooks.getBrowserContext();
//			  context.cookies().saveToFile("data/cookies.txt");
		  }catch (Exception e){
			  System.out.println(e);
		}
	}
	public void MyropaLogoOnLoginPage(String string) {
		  try {
//			  assertThat(page.getByRole(AriaRole.IMG, new Page.GetByRoleOptions().setName(string))).isVisible();
		  }catch (Exception e){
			  System.out.println(e);
		}
	}



}

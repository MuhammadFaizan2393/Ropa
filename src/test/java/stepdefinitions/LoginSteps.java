package stepdefinitions;


import com.microsoft.playwright.*;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import Utils.UserData;
import Utils.PropertiesOperations;
//import jdk.jfr.internal.Utils;
import pages.*;

import java.util.List;

public class LoginSteps extends BasePage {

    LoginPage loginPage;
    MachineSelectionPage machineSelectionPage;
    MachineSelectionSteps machineSelectionSteps;

    Page page;
    BrowserContext context;
    public LoginSteps() {
        this.page = Hooks.getPage();
        this.context = Hooks.getBrowserContext();
    }

    @Given("user launched {string} application")
    public void user_launched_myROPA_application(String value) {
        try {
//            this.page= Hooks.getPage();
            String value1 = PropertiesOperations.getPropertyValueByKey(value);
            page.navigate(value1);
//            Thread.sleep(5000);
            loginPage = new LoginPage(page);
            Hooks.setPage(page);
            Hooks.setBrowserContext(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @When("I login with all users")
    public void I_login_with_all_users(String username, String password) throws Exception {

        List<String[]> users = UserData.getUsers("src/test/resources/users.csv");
        for (String[] user : users) {
            username = user[0];
            password = user[1];
            loginUser(username, password);
        }
        loginPage = new LoginPage(page);
        loginPage.login(username, password);
//        loginPage = new LoginPage(page);
//        loginPage.login(username, password);
    }
    private void loginUser(String username, String password) {
        page.navigate("https://yourapp.com/login");
        page.fill("#username", username);
        page.fill("#password", password);
        page.click("#loginButton");
        page.waitForSelector("#loggedInElement"); // Adjust this according to your application
        // Optionally, log out the user or reset the state for the next login
    }@When("user logged in the app using username {string} and password {string}")
    public void user_logged_in_the_app_using_username_and_password(String username, String password) throws Exception {
        loginPage = new LoginPage(page);
        loginPage.login(username, password);
    }
    @When("user is able to see {string} logo on login page")
    public void user_is_able_to_see_myROPA_logo_on_login_page(String string) throws Exception {
        loginPage.MyropaLogoOnLoginPage(string);
    }

    @Then("^user clicks on the Login button$")
    public void ClicksLoginButton() {
        loginPage.ClicksLoginBtn();
    }
    @Then("^user should be able to log in$")
    public void logInSuccessful() {
        loginPage.loginSuccessful();

    }
    @Then("user Verify that error message is displayed {string}")
    public void logInUnSuccessful(String string) {
        loginPage.loginUnSuccessful(string);

    }
    @Then("user verify the username field is visible and editable")
    public void UsernameisVisibleandEditable() {
        loginPage.UsernameisVisibleandEditable();

    }
    @Then("user verify the password field is visible and editable")
    public void user_verify_the_password_field_is_Editable() {
        loginPage.PasswordisEditable();

    }
    @Then("user verify the login btn is visible and clickable")
    public void user_verify_the_password_field_is_clickable() {
        loginPage.LoginisClickable();

    }

}

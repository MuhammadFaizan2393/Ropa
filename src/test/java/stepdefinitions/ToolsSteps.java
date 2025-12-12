package stepdefinitions;

import io.cucumber.java.en.Then;

import com.microsoft.playwright.*;
import org.junit.Assert;
import pages.*;

import java.io.IOException;

public class ToolsSteps extends BasePage {
    SlidingWindowChecker slidingWindowChecker;

    Page page;
//    Just to Push

    public ToolsSteps() {

        this.page = Hooks.getPage();
    }

    @Then("user lands on Tools page")
    public void user_lands_on_Download_Center_page() throws InterruptedException {
        slidingWindowChecker = new SlidingWindowChecker(page);
        slidingWindowChecker.IsVisible();
    }
    @Then("user compares the sliding windows")
    public void user_compares_the_sliding_windows() throws InterruptedException, IOException {
        slidingWindowChecker.SlidinWindowCompare();
    }
    @Then("user clicks on the Machine")
    public void user_clicks_on_the_Machine() throws Exception {
        slidingWindowChecker.ClickLocator();
    }
   @Then("user clicks on the Active Machines")
    public void user_clicks_on_the_Active_Machine() throws Exception {
        slidingWindowChecker.ClickLocator1();
    }

}
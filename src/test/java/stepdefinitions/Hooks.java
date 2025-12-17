//package stepdefinitions;
//
//import Utils.PropertiesOperations;
//import Utils.ExtentManager;
//import com.aventstack.extentreports.ExtentReports;
//import com.aventstack.extentreports.ExtentTest;
//import com.microsoft.playwright.Browser;
//import com.microsoft.playwright.BrowserContext;
//import com.microsoft.playwright.Page;
//import com.microsoft.playwright.Playwright;
//import org.json.JSONArray;
//import org.testng.annotations.*;
//
//import java.nio.file.Path;
//import java.nio.file.Paths;
//
//import io.cucumber.java.Scenario;
//
//import java.io.FileNotFoundException;
//
//import Utils.LoggingUtils;
//import org.testng.annotations.BeforeMethod;
//import org.testng.annotations.AfterMethod;
//import io.cucumber.java.AfterStep;
//import io.cucumber.java.Before;
//import pages.BasePage;
//
//public class Hooks extends BasePage {
//    public static Scenario scenario;
//    public static JSONArray scenarioData;
//
//    LoggingUtils logger;
//    static Playwright playwright;
//    static Browser browser;
//
//    // New instance for each test method.
//    private static BrowserContext context;
//    // Declare static fields
//    private static Page page;
//    public static ExtentTest features;
//    public static ExtentReports extent;
//    public static ExtentTest scenarioDef;
//    public static ExtentTest featureTest;
//    public static void createReport(String featureName, String scenarioName) {
//        features = extent.createTest(featureName);
//        scenarioDef = features.createNode(scenarioName);
//    }
//
//    public static Scenario getScenario() {
//        return Hooks.scenario;
//    }
//    // Setter method for page (or use dependency injection)
//    public static void setPage(Page page) throws InterruptedException {
//        Hooks.page = page;
//        Thread.sleep(3000);
//    }
//    public static ExtentTest getScenarioDef() {
//        return scenarioDef;
//    }
//    public static Page getPage() {
//        return Hooks.page;
//    }
//    public static void setBrowserContext(BrowserContext  Context) throws InterruptedException {
//        Hooks.context = context;
//    }
//
//    public static BrowserContext getBrowserContext() {
//        return Hooks.context;
//    }
//
//
////    @BeforeClass
////    void launchBrowser() {
////        playwright = Playwright.create();
////        browser = playwright.chromium().launch();
////    }
//
//    @Before
//    public void setUp(Scenario scenario) throws InterruptedException {
//        this.scenario = scenario;
//        String browser = PropertiesOperations.getPropertyValueByKey("browserConfig","browser");
////        String brow=System.getProperty("browser");
//        page = createPlaywrightPageInstance(browser);
//        setPage(page);
//        String featureName = scenario.getUri().toString().split("/")[
//                scenario.getUri().toString().split("/").length - 1].replace(".feature", "");
//
//        if (extent == null) {
//            extent = ExtentManager.getInstance();
//        }
//
//        // Optional: derive feature name from scenario's URI if you want to group them
//        String featuresName = scenario.getUri() != null ? scenario.getUri().getPath() : "Default Feature";
//
//        featureTest = extent.createTest(featuresName);
//        scenarioDef = featureTest.createNode(scenario.getName());
//    }
//
////    @BeforeMethod
////    void createContextAndPage() {
////        context = browser.newContext();
////        page = context.newPage();
////    }
//
//    @AfterMethod
//    @AfterStep
//    public void TakeScreenshotFailure(Scenario scenario) throws FileNotFoundException {
//        if (scenario.isFailed() || String.valueOf(scenario.getStatus()).contains("undefined")) {
//            captureScreenshot(scenario);
//        }
//
//    }
//
////    @AfterMethod
////    void closeContext() {
////        context.close();
////        playwright.close();
////    }
//
//    private static void captureScreenshot(Scenario scenario) {
//        try {
//
//            byte[] screenshot = page.screenshot();
//            String screenshotFileName = "screenshot_" + System.currentTimeMillis() + ".png";
//
//            // Set the path where you want to save the screenshot
//            Path screenshotPath = Paths.get("target/Screenshots", screenshotFileName);
//
//            // Save the screenshot
//            page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));
//
//            // Attach the screenshot to the Cucumber report
//            scenario.attach(screenshot, "image/png", "Screenshot: " + screenshotFileName);
//        } catch (Exception e) {
//            // Handle the exception (e.g., log it)
//            e.printStackTrace();
//        }
//    }
//
//
//}

package stepdefinitions;

import Utils.PropertiesOperations;
import Utils.ExtentManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.microsoft.playwright.*;
import io.cucumber.java.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import pages.BasePage;

public class Hooks extends BasePage {
    public static Scenario scenario;
    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext context;
    private static Page page;

    public static ExtentReports extent;
    public static ExtentTest featureTest;
    public static ExtentTest scenarioDef;

    // ===== Getters & Setters =====
    public static Page getPage() {
        return Hooks.page;
    }

    public static BrowserContext getBrowserContext() {
        return Hooks.context;
    }

    public static Scenario getScenario() {
        return Hooks.scenario;
    }

    public static ExtentTest getScenarioDef() {
        return scenarioDef;
    }

    public static void setBrowserContext(BrowserContext ctx) {
        Hooks.context = ctx; // ✅ fixed
    }

    public static void setPage(Page pg) {
        Hooks.page = pg;
    }

    // ===== Hooks =====
    @Before
    public void setUp(Scenario scenario) {
        Hooks.scenario = scenario;

        // Read browser type from config
        String browserName = PropertiesOperations.getPropertyValueByKey("browserConfig", "browser");
        playwright = Playwright.create();

        switch (browserName.toLowerCase()) {
            case "firefox":
                browser = playwright.firefox().launch(new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setArgs(Arrays.asList("--start-maximized")));
                break;
            case "webkit":
                browser = playwright.webkit().launch(new BrowserType.LaunchOptions()
                        .setHeadless(false));
                break;
            default: // chromium
                browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setArgs(Arrays.asList("--start-maximized")));
                break;
        }

        // ✅ Full screen / maximized browser window
        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(null)); // disable default viewport (opens maximized)

        page = context.newPage();
        setPage(page);

        // Setup Extent Reports
        if (extent == null) {
            extent = ExtentManager.getInstance();
        }

        String featureName = scenario.getUri().toString()
                .substring(scenario.getUri().toString().lastIndexOf("/") + 1)
                .replace(".feature", "");

        featureTest = extent.createTest(featureName);
        scenarioDef = featureTest.createNode(scenario.getName());
    }

    @AfterStep
    public void takeScreenshotOnStep(Scenario scenario) {
        if (scenario.isFailed()) {
            captureScreenshot(scenario);
        }
    }

    @After
    public void tearDown(Scenario scenario) {
        // Screenshot if failed at scenario end
        if (scenario.isFailed()) {
            captureScreenshot(scenario);
        }

        // Close everything
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    // ===== Helper =====
    private static void captureScreenshot(Scenario scenario) {
        try {
            byte[] screenshot = page.screenshot();
            String screenshotFileName = "screenshot_" + System.currentTimeMillis() + ".png";

            // Save screenshot to target folder
            Path screenshotPath = Paths.get("target/Screenshots", screenshotFileName);
            page.screenshot(new Page.ScreenshotOptions().setPath(screenshotPath));

            // Attach to Cucumber report
            scenario.attach(screenshot, "image/png", "Screenshot: " + screenshotFileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

//package pages;
//
//import com.microsoft.playwright.Browser;
//import com.microsoft.playwright.BrowserType;
//import com.microsoft.playwright.BrowserType.LaunchOptions;
//import com.microsoft.playwright.Page;
//import com.microsoft.playwright.Playwright;
//
//public abstract class BasePage {
//
//  protected Browser browser;
//  protected Page page;
//
//  public Page createPlaywrightPageInstance(String browserTypeAsString) {
//     BrowserType browserType = null;
//     LaunchOptions lp = new LaunchOptions();
//
//     switch (browserTypeAsString) {
//     case "Firefox":
//        browserType = Playwright.create().firefox();
//        break;
//     case "Chromium":
//        browserType = Playwright.create().chromium();
//        break;
//     case "Safari":
//        browserType = Playwright.create().webkit();
//        break;
//
//     }
//     if (browserType == null) {
//        throw new IllegalArgumentException("Could not launch a browser for type " + browserTypeAsString);
//     }
//
//     browser = browserType.launch(new LaunchOptions().setHeadless(false));
//     page = browser.newPage();
////     page.setDefaultTimeout(1000000);
//
//        return page;
//
//  }
//
//}
//
//
//
//
//
//
//


package pages;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Browser.NewContextOptions;

import java.util.Arrays;

public abstract class BasePage {

    protected Browser browser;
    protected Page page;

    public Page createPlaywrightPageInstance(String browserTypeAsString) {
        BrowserType browserType = null;

        switch (browserTypeAsString) {
            case "Firefox":
                browserType = Playwright.create().firefox();
                break;
            case "Chromium":
                browserType = Playwright.create().chromium();
                break;
            case "Safari":
                browserType = Playwright.create().webkit();
                break;
        }

        if (browserType == null) {
            throw new IllegalArgumentException("Could not launch a browser for type " + browserTypeAsString);
        }

        // Launch browser maximized
        browser = browserType.launch(new LaunchOptions()
                .setHeadless(false)
                .setArgs(Arrays.asList("--start-maximized")));

        // Create page with full window viewport
        page = browser.newContext(new NewContextOptions()
                        .setViewportSize(null)) // null => uses full browser window
                .newPage();

        return page;
    }
}
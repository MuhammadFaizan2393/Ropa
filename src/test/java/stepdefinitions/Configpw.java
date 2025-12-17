package stepdefinitions;

import com.microsoft.playwright.*;
public class Configpw {

       public static Browser browser;
        static {
            try {
                browser = Playwright.create().chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
            } catch (PlaywrightException e) {
                e.printStackTrace();
            }
        }

//        public static Browser newBrowserContext() {
//            return browser.newContext();
//        }

}

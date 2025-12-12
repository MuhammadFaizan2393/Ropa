package helper;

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

}

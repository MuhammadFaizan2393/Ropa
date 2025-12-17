//package api;
//
//import com.microsoft.playwright.*;
//
//import java.util.Map;
//
//public class BaseApiTest {
//    protected static Playwright playwright;
//    protected static APIRequestContext requestContext;
//
//    public static void setup() {
//        playwright = Playwright.create();
//        requestContext = playwright.request().newContext(new APIRequest.NewContextOptions()
//                .setBaseURL("https://jsonplaceholder.typicode.com") // Set Base URL
//                .setExtraHTTPHeaders(Map.of("Content-Type", "application/json"))); // Default Headers
//    }
//
//    public static void tearDown() {
//        if (playwright != null) {
//            playwright.close();
//        }
//    }
//}

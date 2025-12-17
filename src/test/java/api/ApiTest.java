//package api;
//
//import com.microsoft.playwright.APIResponse;
//import org.junit.jupiter.api.*;
//
//public class ApiTest extends BaseApiTest {
//
//    @BeforeAll
//    static void init() {
//        setup(); // Initialize Playwright
//    }
//
//    @Test
//    public void testGetRequest() {
//        APIResponse response = ApiHelper.sendGetRequest("/posts/1");
//        Assertions.assertEquals(200, response.status());
//        System.out.println("Response: " + response.text());
//    }
//
//    @Test
//    public void testPostRequest() {
//        String body = "{ \"title\": \"foo\", \"body\": \"bar\", \"userId\": 1 }";
//        APIResponse response = ApiHelper.sendPostRequest("/posts", body);
//        Assertions.assertEquals(201, response.status());
//        System.out.println("Response: " + response.text());
//    }
//
//    @AfterAll
//    static void cleanup() {
//        tearDown(); // Close Playwright
//    }
//}

//package stepdefinitions;
//
//import api.ApiHelper;
//import com.microsoft.playwright.APIResponse;
//import io.cucumber.java.en.*;
//import org.junit.jupiter.api.Assertions;
//
//public class ApiTestSteps {
//    private APIResponse response;
//
//    @When("I send a GET request to {string}")
//    public void iSendAGetRequestTo(String endpoint) {
//        response = ApiHelper.sendGetRequest(endpoint);
//    }
//
//    @Then("the response status should be {int}")
//    public void theResponseStatusShouldBe(int statusCode) {
//        Assertions.assertEquals(statusCode, response.status());
//    }
//
//    @And("the response body should contain {string}")
//    public void theResponseBodyShouldContain(String expectedText) {
//        Assertions.assertTrue(response.text().contains(expectedText));
//    }
//}

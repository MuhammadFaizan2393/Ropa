//package api;
//
//import com.microsoft.playwright.APIResponse;
//import java.util.Map;
//
//public class ApiHelper extends BaseApiTest {
//
//    public static APIResponse sendGetRequest(String endpoint) {
//        return requestContext.get(endpoint);
//    }
//
//    public static APIResponse sendPostRequest(String endpoint, String body) {
//        return requestContext.post(endpoint, APIRequestContext.PostOptions.create()
//                .setData(body));
//    }
//
//    public static APIResponse sendPutRequest(String endpoint, String body) {
//        return requestContext.put(endpoint, APIRequestContext.PutOptions.create()
//                .setData(body));
//    }
//
//    public static APIResponse sendDeleteRequest(String endpoint) {
//        return requestContext.delete(endpoint);
//    }
//}

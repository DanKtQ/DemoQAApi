package tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import objectData.requestObject.RequestAccount;
import objectData.responseObject.ResponseAccountGetSuccess;
import objectData.responseObject.ResponseAccountSuccess;
import objectData.responseObject.ResponseTokenSuccess;
import org.testng.Assert;
import org.testng.annotations.Test;
import propertyUtility.PropertyUtility;

public class CreateAccountTest {

    public String userId;
    public String token;
    public RequestAccount requestAccountBody;

    @Test
    public void testMethod() {
        System.out.println("Step 1: Create new account");
        createAccount();;
        System.out.println();

        System.out.println("Step 2: Generate new token");
        generateToken();
        System.out.println();

        System.out.println("Step 3: Get new account");
        getSpecificAccount();
    }

    public void createAccount(){
        // Client configuration
        RequestSpecification requestSpecification = RestAssured.given();
        requestSpecification.baseUri("https://demoqa.com/");
        requestSpecification.contentType("application/json");

        // Defining the Request
        PropertyUtility propertyUtility = new PropertyUtility("requestData/CreateAccountData");
        requestAccountBody = new RequestAccount(propertyUtility.getAllData());
//        JSONObject createUserBody = new JSONObject();
//        createUserBody.put("userName", "TestAutomation22" + System.currentTimeMillis());
//        createUserBody.put("password", "1234.!Password");
        requestSpecification.body(requestAccountBody);

        // Interaction with Response
        Response response = requestSpecification.post("Account/v1/User");
        System.out.println(response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(),201);
        System.out.println(response.getStatusLine());

        // Validating the responseBody
//        ResponseBody responseBody = response.getBody();
        ResponseAccountSuccess responseAccountBody = response.body().as(ResponseAccountSuccess.class);
        System.out.println(responseAccountBody.getUserID());
        userId = responseAccountBody.getUserID();
        Assert.assertEquals(responseAccountBody.getUsername(), requestAccountBody.getUserName());
    }

    public void generateToken(){
        RequestSpecification requestSpecification = RestAssured.given();
        requestSpecification.baseUri("https://demoqa.com/");
        requestSpecification.contentType("application/json");

        requestSpecification.body(requestAccountBody);
        Response response = requestSpecification.post("Account/v1/GenerateToken");
        System.out.println(response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(),200);
        System.out.println(response.getStatusLine());

        ResponseTokenSuccess responseTokenSuccess = response.body().as(ResponseTokenSuccess.class);
        System.out.println(responseTokenSuccess.getToken());
        token = responseTokenSuccess.getToken();
        System.out.println(responseTokenSuccess.getStatus());
        Assert.assertEquals(responseTokenSuccess.getStatus(), "Success");
        System.out.println(responseTokenSuccess.getResult());
        Assert.assertEquals(responseTokenSuccess.getResult(), "User authorized successfully.");
    }

    public void getSpecificAccount(){
        RequestSpecification requestSpecification = RestAssured.given();
        requestSpecification.baseUri("https://demoqa.com/");
        requestSpecification.contentType("application/json");
        requestSpecification.header("Authorization","Bearer " + token);

        Response response = requestSpecification.get("Account/v1/User/" + userId);
        System.out.println(response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(),200);
        System.out.println(response.getStatusLine());
        ResponseAccountGetSuccess responseAccountGetSuccess = response.body().as(ResponseAccountGetSuccess.class);
        Assert.assertEquals(responseAccountGetSuccess.getUsername(), requestAccountBody.getUserName());
    }


}

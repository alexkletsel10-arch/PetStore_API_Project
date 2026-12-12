package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertFalse;

public class LoginUserTest extends TestBase {

    @Test(dataProvider = "loginUser", dataProviderClass = DataProviders.class)
    public void loginUserSuccessTest(String username, String password) {
        String response = given()
                .accept(ContentType.JSON)
                .queryParam("username", username)
                .queryParam("password", password)
                .when()
                .get(ApiEndpoints.USER_LOGIN)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200)
                .extract().asString();

        System.out.println("Login response: " + response);
        assertFalse(response.isEmpty(), "Login response should not be empty");
    }

    // Known API issue (documentation mismatch):
    // According to Swagger, GET /user/login with invalid username/password should return 400 "Invalid username/password supplied".
    // Actual API behavior: the server accepts any username and password (including empty values)
    // and returns 200 with "logged in user session:...".
    // The test keeps the documented expected status 400 and is disabled until the API is fixed.
    @Test(dataProvider = "invalidLoginUser", dataProviderClass = DataProviders.class, enabled = false)
    public void loginUserWithInvalidDataNegativeTest(String username, String password) {
        given()
                .accept(ContentType.JSON)
                .queryParam("username", username)
                .queryParam("password", password)
                .when()
                .get(ApiEndpoints.USER_LOGIN)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(400);
    }
}

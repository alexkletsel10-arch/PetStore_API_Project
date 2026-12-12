package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class LogoutUserTest extends TestBase {

    @Test(dataProvider = "loginUser", dataProviderClass = DataProviders.class)
    public void logoutUserSuccessTest(String username, String password) {
        // Step 1: log in before logging out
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
                .statusCode(200);

        System.out.println("Logged in username: " + username);

        // Step 2: log out
        given()
                .accept(ContentType.JSON)
                .when()
                .get(ApiEndpoints.USER_LOGOUT)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);
    }
}

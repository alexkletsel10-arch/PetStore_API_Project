package com.petstore.core.restassured.user;

import com.petstore.constants.ApiEndpoints;
import com.petstore.core.TestBase;
import com.petstore.core.utils.DataProviders;
import com.petstore.dto.UserDto;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UpdateUserTest extends TestBase {

    // Precondition: create the user that will be updated
    // testArgs contains the parameters of the test method (from the DataProvider)
    @BeforeMethod
    public void createUserPrecondition(Method method, Object[] testArgs) {
        if (!"updateUserSuccessTest".equals(method.getName())) {
            return;
        }

        String username = (String) testArgs[0];
        String password = (String) testArgs[1];

        UserDto newUser = UserDto.builder()
                .username(username)
                .password(password)
                .build();

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newUser)
                .when()
                .post(ApiEndpoints.USER)
                .then()
                .log().status()
                .assertThat()
                .statusCode(200);

        System.out.println("Created username: " + username);
    }

    @Test(dataProvider = "updateUser", dataProviderClass = DataProviders.class)
    public void updateUserSuccessTest(String username, String password, String firstName,
                                      String lastName, String email, String phone, int userStatus) {
        UserDto updatedUser = UserDto.builder()
                .username(username)
                .password(password)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phone(phone)
                .userStatus(userStatus)
                .build();

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .pathParam("username", username)
                .body(updatedUser)
                .log().body()
                .when()
                .put(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(200);
    }

    // Expected per Swagger: 400 Invalid user supplied (sent with an invalid JSON body).
    // The actual API behavior has not been verified yet, so the test is disabled.
    // Enable it after checking the real response.
    @Test(dataProvider = "updateNonExistingUser", dataProviderClass = DataProviders.class, enabled = false)
    public void updateUserWithInvalidBodyNegativeTest(String username, String firstName, String lastName) {
        // Invalid JSON: "id" has no value, so the server cannot parse the body
        String invalidJson = """
                {
                  "id": ,
                  "username": "%s",
                  "firstName": "%s",
                  "lastName": "%s"
                }
                """.formatted(username, firstName, lastName);

        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .pathParam("username", username)
                .body(invalidJson)
                .log().body()
                .when()
                .put(ApiEndpoints.USER_BY_USERNAME)
                .then()
                .log().status()
                .log().body()
                .assertThat()
                .statusCode(400);
    }
}
